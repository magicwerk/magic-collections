package org.magicwerk.brownies.collections.sandbox;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

import org.magicwerk.brownies.collections.GapList;
import org.magicwerk.brownies.collections.IList;
import org.magicwerk.brownies.core.SystemTools;
import org.magicwerk.brownies.core.SystemTools.Os;
import org.magicwerk.brownies.core.exec.Exec;
import org.magicwerk.brownies.core.exec.Exec.ExecEnvSetter;
import org.magicwerk.brownies.core.files.FilePath;
import org.magicwerk.brownies.core.files.FileTools;
import org.magicwerk.brownies.core.logback.LogbackTools;
import org.magicwerk.brownies.core.reflect.ClassPathTools;
import org.magicwerk.brownies.test.TestEnvironment;
import org.magicwerk.brownies.tools.dev.tools.JavaTools;
import org.magicwerk.brownies.tools.runner.JavaRunner;
import org.slf4j.Logger;

/**
 * Run test with activated JIT log and open JITWatch to analyze it.
 */
public class ShowStreamPerformanceJit {

	static final Logger LOG = LogbackTools.getConsoleLogger();

	static final String JitLogFile = "output/jit.log";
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
		IList<String> jvmArgs = GapList.create("-XX:+UnlockDiagnosticVMOptions", "-XX:+TraceClassLoading", "-XX:+LogCompilation", "-XX:LogFile=" + JitLogFile);
		new JavaRunner().setMainMethod(MainMethod).setJvmArgs(jvmArgs).run();

	}

	static final String SYS_PROP_LOGFILE = "jitwatch.logfile";
	// Not yet supported in JITWatch 1.4.7, but in used development version, see
	// https://github.com/AdoptOpenJDK/jitwatch/commit/40c4ac0e6d8776fe23b4c411f193d860f1098f11
	static final String SYS_PROP_CLASSES = "jitwatch.classpath";
	static final String SYS_PROP_SOURCES = "jitwatch.sourcepath";

	/**
	 * Run JITWatch to analyzed created JIT log.
	 */
	void runJitWatch() {
		FilePath prjDir = TestEnvironment.getCurrentBrowniesProjectDir();
		FilePath c1 = TestEnvironment.getClassDir(prjDir);
		FilePath c2 = TestEnvironment.getTestClassDir(prjDir);
		FilePath s1 = TestEnvironment.getSourceDir(prjDir);
		FilePath s2 = TestEnvironment.getTestSourceDir(prjDir);
		String c = ClassPathTools.getClassPath(c1.getPath(), c2.getPath());
		String s = ClassPathTools.getClassPath(s1.getPath(), s2.getPath());
		String logFile = FileTools.getAbsolutePath(JitLogFile);

		FilePath jwDir = FilePath.of("C:\\dev\\Java\\JITWatch");
		String jw = "jitwatch.bat";

		String argLogFile = SystemTools.buildPropertyString(SYS_PROP_LOGFILE, logFile);
		String argClasses = SystemTools.buildPropertyString(SYS_PROP_CLASSES, c);
		String argSources = SystemTools.buildPropertyString(SYS_PROP_SOURCES, s);

		String bin = new JavaTools().getJava8Bin();
		BiConsumer<Os, Map<String, String>> envSetter = ExecEnvSetter.prependPath(bin);
		new Exec().setDirectory(jwDir).setUseShell(true).setEnvSetter(envSetter).setArgs(jw, argLogFile, argClasses, argSources)
				.setThrowOnError(true).executeSync();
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
