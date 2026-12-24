// Imports a C header (il2cpp_ghidra.h) into the current program's data type manager.
// Usage: -postScript ImportHeader.java <header-file> <out-gdt-file>
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import ghidra.app.script.GhidraScript;
import ghidra.app.util.cparser.C.CParserUtils;
import ghidra.program.model.data.DataType;
import ghidra.program.model.data.DataTypeConflictHandler;
import ghidra.program.model.data.DataTypeManager;
import ghidra.program.model.data.FileDataTypeManager;

public class ImportHeader extends GhidraScript {
    @Override
    protected void run() throws Exception {
        String[] args = getScriptArgs();
        DataTypeManager dtm = currentProgram.getDataTypeManager();
        long t0 = System.currentTimeMillis();
        FileDataTypeManager fdtm = CParserUtils.parseHeaderFiles(
            new DataTypeManager[] { dtm },
            new String[] { args[0] },
            null,
            new String[0],
            args[1],
            monitor);
        println("ImportHeader parsed archive in " + (System.currentTimeMillis() - t0) + "ms");
        List<DataType> list = new ArrayList<>();
        Iterator<DataType> it = fdtm.getAllDataTypes();
        while (it.hasNext()) {
            list.add(it.next());
        }
        dtm.addDataTypes(list, DataTypeConflictHandler.REPLACE_HANDLER, monitor);
        println("ImportHeader added types=" + list.size() + " totalMs=" + (System.currentTimeMillis() - t0));
    }
}
