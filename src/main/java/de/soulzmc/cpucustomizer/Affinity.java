package de.soulzmc.cpucustomizer;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;

/** Bindet den aufrufenden Thread unter Windows an einen Kern (0 = alle Kerne). */
final class Affinity {
    private static boolean pinned;

    static void apply(int core) {
        if (!System.getProperty("os.name").startsWith("Windows")) return;
        if (core == 0 && !pinned) return; // nichts anfassen, solange nie gebunden
        int threads = Math.min(63, Runtime.getRuntime().availableProcessors());
        long mask = core == 0 ? (1L << threads) - 1 : 1L << (Math.min(core, threads) - 1);
        try {
            Linker linker = Linker.nativeLinker();
            SymbolLookup kernel = SymbolLookup.libraryLookup("kernel32", Arena.global());
            var current = linker.downcallHandle(kernel.find("GetCurrentThread").orElseThrow(),
                    FunctionDescriptor.of(ValueLayout.ADDRESS));
            var set = linker.downcallHandle(kernel.find("SetThreadAffinityMask").orElseThrow(),
                    FunctionDescriptor.of(ValueLayout.JAVA_LONG, ValueLayout.ADDRESS, ValueLayout.JAVA_LONG));
            MemorySegment handle = (MemorySegment) current.invokeExact();
            long previous = (long) set.invokeExact(handle, mask);
            if (previous != 0) pinned = core != 0;
            System.out.println("[CPU-Customizer] Haupt-Thread Kern=" + (core == 0 ? "alle" : core)
                    + (previous == 0 ? " fehlgeschlagen" : " gesetzt"));
        } catch (Throwable e) {
            System.out.println("[CPU-Customizer] Kern-Bindung nicht moeglich: " + e);
        }
    }
}
