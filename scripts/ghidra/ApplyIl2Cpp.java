// Applies Il2CppDumper script.json names and (best-effort) C signatures to a Ghidra program.
// Usage: -postScript ApplyIl2Cpp.java <path-to-script.json>
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import ghidra.app.cmd.function.ApplyFunctionSignatureCmd;
import ghidra.app.script.GhidraScript;
import ghidra.app.util.cparser.C.CParserUtils;
import ghidra.program.model.address.Address;
import ghidra.program.model.data.FunctionDefinitionDataType;
import ghidra.program.model.listing.Function;
import ghidra.program.model.listing.FunctionManager;
import ghidra.program.model.symbol.SourceType;
import ghidra.program.model.symbol.Symbol;

public class ApplyIl2Cpp extends GhidraScript {

    private static final Pattern METHOD_PATTERN = Pattern.compile(
        "\"Address\":\\s*(\\d+),\\s*\"Name\":\\s*\"((?:[^\"\\\\]|\\\\.)*)\",\\s*\"Signature\":\\s*\"((?:[^\"\\\\]|\\\\.)*)\",\\s*\"TypeSignature\":\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");

    private static String unescapeJson(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c != '\\' || i + 1 >= s.length()) {
                sb.append(c);
                continue;
            }
            char n = s.charAt(++i);
            switch (n) {
                case 'n': sb.append('\n'); break;
                case 't': sb.append('\t'); break;
                case 'r': sb.append('\r'); break;
                case 'b': sb.append('\b'); break;
                case 'f': sb.append('\f'); break;
                case '/': sb.append('/'); break;
                case '"': sb.append('"'); break;
                case '\\': sb.append('\\'); break;
                case 'u':
                    if (i + 4 < s.length()) {
                        try {
                            sb.append((char) Integer.parseInt(s.substring(i + 1, i + 5), 16));
                            i += 4;
                        } catch (NumberFormatException e) {
                            sb.append("\\u");
                        }
                    }
                    break;
                default: sb.append(n);
            }
        }
        return sb.toString();
    }

    private static String sanitize(String name) {
        StringBuilder sb = new StringBuilder(name.length());
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9')
                    || c == '_' || c == '$' || c == '.' || c == '-' || c == '@') {
                sb.append(c);
            } else {
                sb.append('_');
            }
        }
        return sb.toString();
    }

    @Override
    protected void run() throws Exception {
        String[] args = getScriptArgs();
        if (args.length < 1) {
            printerr("Usage: ApplyIl2Cpp.java <script.json>");
            return;
        }
        File jsonFile = new File(args[0]);
        String text = new String(Files.readAllBytes(jsonFile.toPath()), StandardCharsets.UTF_8);

        FunctionManager fm = currentProgram.getFunctionManager();
        Address base = currentProgram.getImageBase();
        SourceType user = SourceType.USER_DEFINED;

        Matcher m = METHOD_PATTERN.matcher(text);
        int total = 0, named = 0, created = 0, sigOk = 0, sigFail = 0, renamedExisting = 0, labels = 0;
        while (m.find()) {
            total++;
            long rva = Long.parseLong(m.group(1));
            String name = sanitize(unescapeJson(m.group(2)));
            String sig = unescapeJson(m.group(3));
            if (sig.endsWith(";")) {
                sig = sig.substring(0, sig.length() - 1);
            }
            Address addr = base.add(rva);

            Function f = fm.getFunctionAt(addr);
            if (f == null) {
                Function containing = fm.getFunctionContaining(addr);
                if (containing != null) {
                    // Shared generic / folded code: just drop a label, do not rename the owner.
                    try {
                        createLabel(addr, name, true, user);
                        labels++;
                    } catch (Exception e) { /* duplicate */ }
                    continue;
                }
                try {
                    f = createFunction(addr, name);
                    if (f != null) created++;
                } catch (Exception e) { /* fallthrough */ }
            } else {
                try {
                    f.setName(name, user);
                    renamedExisting++;
                } catch (Exception e) {
                    // duplicate or invalid: uniquify with rva
                    try {
                        f.setName(name + "_" + Long.toHexString(rva), user);
                        renamedExisting++;
                    } catch (Exception e2) { /* skip */ }
                }
            }
            if (f != null) named++;

            if (f != null) {
                try {
                    FunctionDefinitionDataType fdef = CParserUtils.parseSignature(null, currentProgram, sig, false);
                    if (fdef != null) {
                        fdef.setName(f.getName());
                        boolean ok = new ApplyFunctionSignatureCmd(addr, fdef, user).applyTo(currentProgram);
                        if (ok) sigOk++; else sigFail++;
                    } else {
                        sigFail++;
                    }
                } catch (Throwable t) {
                    sigFail++;
                }
            }
            if (total % 20000 == 0) {
                println("progress: " + total + " name=" + named + " sigOk=" + sigOk + " sigFail=" + sigFail);
            }
        }
        println("ApplyIl2Cpp DONE total=" + total + " named=" + named + " created=" + created + " renamed=" + renamedExisting
                + " labels=" + labels + " sigOk=" + sigOk + " sigFail=" + sigFail);
    }
}
