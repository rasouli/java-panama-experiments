package rs.pub.reza.panama.errorhandling;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.SymbolLookup;
import java.lang.invoke.MethodHandle;

public class LibCDownCallHelpers implements AutoCloseable {

    private final Arena memoryArena;
    private final Linker linker = Linker.nativeLinker();

    private final SymbolLookup libCSymbolLookup;

    public LibCDownCallHelpers(Arena lookupArena) {
        this.memoryArena = lookupArena;
        this.libCSymbolLookup = SymbolLookup.libraryLookup("libc.so.6", memoryArena);
    }

    public MethodHandle findDownCallHandle(String functionName, FunctionDescriptor descriptor) {
        return linker.downcallHandle(
                libCSymbolLookup.findOrThrow(functionName),
                descriptor
        );
    }

    public MethodHandle findDownCallHandleWithLinkerOptions(String functionName, FunctionDescriptor descriptor, Linker.Option... options) {
        return linker.downcallHandle(
                libCSymbolLookup.findOrThrow(functionName),
                descriptor,
                options
        );
    }

    @Override
    public void close() throws Exception {
        memoryArena.close();
    }
}
