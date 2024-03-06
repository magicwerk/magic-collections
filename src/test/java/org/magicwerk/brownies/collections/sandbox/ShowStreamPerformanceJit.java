package org.magicwerk.brownies.collections.sandbox;

import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Predicate;

import org.magicwerk.brownies.collections.GapList;
import org.magicwerk.brownies.collections.IList;
import org.magicwerk.brownies.core.files.FilePath;
import org.magicwerk.brownies.core.logback.LogbackTools;
import org.magicwerk.brownies.dev.tools.BrowniesJitWatchTool;
import org.magicwerk.brownies.tools.dev.jvm.JitWatchTool;
import org.magicwerk.brownies.tools.runner.JavaRunner;
import org.slf4j.Logger;

/**
 * Run test with activated JIT log and open JITWatch to analyze it.
 * <p>
 * - Execute ShowStreamPerformanceJit:
 * - - runTestWithJitLog() run test and write file jit.log
 * - - runJitWatch() starts JITWatch properly configured classpath/sourcepath and reads jit.log
 * - JITWatch: 
 * - - Expand org.magicwerk.brownies.collections.sandbox.ShowStreamPerformanceJit$TestInline
 * - - Select countIfStream() to show TriView
 * - - Select Chain to show Compile Chaing
 */
public class ShowStreamPerformanceJit {

	static final Logger LOG = LogbackTools.getConsoleLogger();

	static final FilePath JitLogFile = FilePath.of("output/jit.log");
	static final String MainMethod = TestInline.class.getName() + ".runStream";

	public static void main(String[] args) {
		new ShowStreamPerformanceJit().run();
	}

	/**
	 * Run test with activated JIT log and open JITWatch to analyze it.
	 */
	void run() {
		runTestWithJitLog();
		runJitWatch();
	}

	/**
	 * Run test in separate JVM with activated JIT log.
	 */
	void runTestWithJitLog() {
		IList<String> jvmArgs = getJitLogJvmArgs(JitLogFile);
		new JavaRunner().setMainMethod(MainMethod).setJvmArgs(jvmArgs).run();
	}

	IList<String> getJitLogJvmArgs(FilePath jitLogFile) {
		return GapList.create("-XX:+UnlockDiagnosticVMOptions", "-XX:+TraceClassLoading", "-XX:+LogCompilation", "-XX:LogFile=" + jitLogFile);
	}

	/**
	 * Run JITWatch to analyzed created JIT log.
	 */
	void runJitWatch() {
		JitWatchTool jwt = new BrowniesJitWatchTool();
		jwt.setJitLogFile(JitLogFile);
		jwt.run();
	}

	static class TestInline {

		public static void runStream() {
			Predicate<Integer> filter = i -> i % 2 == 0;
			Collection<Integer> coll = new ArrayList<>();

			for (long i = 0; i < 10_000_000; i++) {
				countIfStream(coll, filter);
			}
		}

		static <T> long countIfStream(Collection<T> list, Predicate<T> filter) {
			return list.stream().filter(filter).count();
		}

	}
}
