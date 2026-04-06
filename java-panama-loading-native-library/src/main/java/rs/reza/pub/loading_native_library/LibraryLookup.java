package rs.reza.pub.loading_native_library;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.SymbolLookup;
import java.lang.invoke.MethodHandle;

public class LibraryLookup {
    private final Linker linker = Linker.nativeLinker();
    private final SymbolLookup libCSymbolLookup;

    public LibraryLookup(Arena lookupArena, String sharedLibraryPath) {
        this.libCSymbolLookup = SymbolLookup.libraryLookup(sharedLibraryPath, lookupArena);
    }

    public MethodHandle findDownCallHandle(String functionName, FunctionDescriptor descriptor) {
    
        return linker.downcallHandle(
                libCSymbolLookup.findOrThrow(functionName),
                descriptor
        );
    }
}
