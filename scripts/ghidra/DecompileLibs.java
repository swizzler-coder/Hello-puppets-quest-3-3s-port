// Decompiles bundled library namespaces (PuppetMasta, RootMotion, Chronos, Valve) to per-type C files.
// Usage: -postScript DecompileLibs.java <shardIndex> <shardCount> <outDir> <script.json>
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import ghidra.app.decompiler.DecompInterface;
import ghidra.app.decompiler.DecompileResults;
import ghidra.app.script.GhidraScript;
import ghidra.program.model.address.Address;
import ghidra.program.model.listing.Function;
import ghidra.program.model.listing.FunctionManager;

public class DecompileLibs extends GhidraScript {

    private static final Pattern METHOD_PATTERN = Pattern.compile(
        "\"Address\":\\s*(\\d+),\\s*\"Name\":\\s*\"((?:[^\"\\\\]|\\\\.)*)\",\\s*\"Signature\":\\s*\"((?:[^\"\\\\]|\\\\.)*)\",\\s*\"TypeSignature\":\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");

    private static final Set<String> EXCLUDE = new HashSet<>(Arrays.asList(
        "NONE"));

    private static final Set<String> INCLUDE = new HashSet<>(Arrays.asList(
        "UnityEngine", "Unity", "UnityEngineInternal", "UnitySA", "TMPro", "Steamworks", "Valve", "Oculus", "OVR", "OVRPlugin", "OVRSimpleJSON", "SteamVR", "ProBuilder", "ch", "com", "NavMeshComponents", "OPS", "RootMotion", "PuppetMasta", "Chronos", "Internal", "JetBrains", "Newtonsoft", "AOT", "UnityStandardAssets", "TextureArrayInspector", "MS"));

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

    private static String sanitizeFile(String name) {
        StringBuilder sb = new StringBuilder(name.length());
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9')
                    || c == '_' || c == '.' || c == '-' || c == '$' || c == '@') {
                sb.append(c);
            } else {
                sb.append('_');
            }
        }
        String r = sb.toString();
        if (r.length() > 150) {
            r = r.substring(0, 150);
        }
        return r;
    }

    private static class Entry {
        long rva;
        String name;
        String type;
        Entry(long rva, String name, String type) { this.rva = rva; this.name = name; this.type = type; }
    }

    @Override
    protected void run() throws Exception {
        String[] args = getScriptArgs();
        int shard = Integer.parseInt(args[0]);
        int shards = Integer.parseInt(args[1]);
        File outDir = new File(args[2]);
        outDir.mkdirs();

        String text = new String(Files.readAllBytes(new File(args[3]).toPath()), StandardCharsets.UTF_8);
        List<Entry> entries = new ArrayList<>();
        Matcher m = METHOD_PATTERN.matcher(text);
        while (m.find()) {
            long rva = Long.parseLong(m.group(1));
            String name = unescapeJson(m.group(2));
            String type = name.contains("$$") ? name.substring(0, name.indexOf("$$")) : name;
            if (type.startsWith("Method$")) {
                type = type.substring("Method$".length());
            }
            if (type.startsWith(".")) {
                type = type.substring(1);
            }
            String top = type.split("\\.")[0];
            if (!INCLUDE.contains(top)) {
                continue;
            }
            int h = (type.hashCode() & 0x7fffffff) % shards;
            if (h != shard) {
                continue;
            }
            entries.add(new Entry(rva, name, type));
        }
        entries.sort(Comparator.<Entry, String>comparing(e -> e.type).thenComparingLong(e -> e.rva));

        FunctionManager fm = currentProgram.getFunctionManager();
        Address base = currentProgram.getImageBase();
        DecompInterface di = new DecompInterface();
        di.toggleCCode(true);
        di.toggleSyntaxTree(false);
        di.setSimplificationStyle("decompile");
        if (!di.openProgram(currentProgram)) {
            printerr("Failed to open program in decompiler: " + di.getLastMessage());
            return;
        }

        int ok = 0, fail = 0, missing = 0, types = 0;
        String curType = null;
        BufferedWriter w = null;
        StringBuilder sb = new StringBuilder();
        try {
            for (Entry e : entries) {
                if (!e.type.equals(curType)) {
                    if (w != null) {
                        w.write(sb.toString());
                        w.close();
                        sb.setLength(0);
                    }
                    curType = e.type;
                    types++;
                    File out = new File(outDir, sanitizeFile(curType) + ".c");
                    w = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(out, false), StandardCharsets.UTF_8));
                    w.write("// Library type: " + curType + "\n// Decompiled from BONEWORKS GameAssembly.dll (IL2CPP 24.1) via Ghidra 12.2\n\n");
                }
                Address addr = base.add(e.rva);
                Function f = fm.getFunctionAt(addr);
                if (f == null) {
                    missing++;
                    continue;
                }
                DecompileResults res = di.decompileFunction(f, 120, monitor);
                if (res != null && res.decompileCompleted() && res.getDecompiledFunction() != null) {
                    sb.append("// ==== ").append(e.name).append("  @ 0x").append(Long.toHexString(e.rva)).append(" ====\n");
                    sb.append(res.getDecompiledFunction().getC());
                    sb.append("\n\n");
                    ok++;
                } else {
                    sb.append("// ==== ").append(e.name).append("  @ 0x").append(Long.toHexString(e.rva)).append(" ====\n");
                    sb.append("// DECOMPILE FAILED: ").append(res == null ? "null" : res.getErrorMessage()).append("\n\n");
                    fail++;
                }
                if ((ok + fail) % 500 == 0 && (ok + fail) > 0) {
                    println("shard " + shard + " progress: " + (ok + fail) + "/" + entries.size() + " types=" + types);
                    if (monitor.isCancelled()) break;
                }
            }
            if (w != null) {
                w.write(sb.toString());
                w.close();
            }
        } finally {
            di.dispose();
        }
        println("SHARD " + shard + " DONE methods=" + entries.size() + " ok=" + ok + " fail=" + fail + " missing=" + missing + " types=" + types);
    }
}
