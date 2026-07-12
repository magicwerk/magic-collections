package org.magicwerk.brownies.collections;

import org.junit.runner.Computer;
import org.junit.runner.JUnitCore;
import org.junit.runner.Result;
import org.magictest.MagicTest;
import org.magictest.client.Test;
import org.magicwerk.brownies.collections.guava.BigListTestGuava;
import org.magicwerk.brownies.collections.guava.CollectionAsSetTestGuava;
import org.magicwerk.brownies.collections.guava.GapListTestGuava;
import org.magicwerk.brownies.collections.guava.IntObjBigListTestGuava;
import org.magicwerk.brownies.collections.guava.IntObjGapListTestGuava;
import org.magicwerk.brownies.collections.guava.Key1CollectionTestGuavaMap;
import org.magicwerk.brownies.collections.guava.KeyCollectionTestGuava;
import org.magicwerk.brownies.collections.guava.KeyCollectionTestGuavaSet;
import org.magicwerk.brownies.collections.guava.KeyListTestGuava;
import org.magicwerk.brownies.collections.guava.KeySetTestGuava;
import org.magicwerk.brownies.core.concurrent.RunnableExecutor;
import org.magicwerk.brownies.core.concurrent.ThreadTools;
import org.magicwerk.brownies.core.concurrent.ThrowingRunnable;
import org.magicwerk.brownies.core.reflect.ReflectTools;
import org.magicwerk.brownies.core.time.Timer;
import org.magicwerk.brownies.files.FilePath;
import org.magicwerk.brownies.platform.logback.LogbackTools;
import org.slf4j.Logger;

/**
 * Run all tests for Brownies-Collections.
 * <p>
 * - All MagicTests in org.magicwerk.brownies.collections <br>
 * - All Guava JUnit tests in org.magicwerk.brownies.collections.guava <br>
 * - Test done by GapListTestCorrectness.testRelease <br>
 * <br>
 * Depending on the execution environment, the number of tests differ: <br>
 * - If run as main application, all tests are executed, including the tests typically run by MagicTest <br>
 * - If run as MagicTest, only the tests not executed by MagicTest are executed <br>
 *
 * @author Thomas Mauch
 */
public class RunAllTest {

	static final Logger LOG = LogbackTools.getConsoleLogger();

	static boolean runTestAll;

	public static void main(String[] args) {
		new RunAllTest().run();
	}

	void run() {
		// Prevent error on shutdown
		// java.util.ServiceConfigurationError: org.magictest.ext.de.schlichtherle.truezip.key.spi.KeyManagerService: 
		//   Provider org.magictest.ext.de.schlichtherle.truezip.fs.archive.zip.PromptingKeyManagerService could not be instantiated
		// at org.magictest.ext.de.schlichtherle.truezip.fs.FsSyncShutdownHook$Hook.run(FsSyncShutdownHook.java:93)
		// Caused by: java.lang.NoClassDefFoundError: org/magictest/ext/de/schlichtherle/truezip/swing/EnhancedPanel
		System.setProperty("java.awt.headless", "true");

		// Typically you will use RunDebugTest to run tests with assertions enabled in a separate source tree.
		// For debugging, it can however be handy to work with the actual sources.
		// In this case, you can uncomment the line below which will change the actual sources.
		// Note that a recompile must be triggered after calling enableDebugCheck(), so enableDebugCheck()/runAllTests()
		// must be executed as two different applications run with a manual recompile between.

		//enableDebugCheck(true);

		runAllTests();
	}

	void enableDebugCheck(boolean enabled) {
		RunDebugTest.enableDebugCheck(FilePath.of("."), enabled);
	}

	void runAllTests() {
		try {
			runTestAll = true;
			runTests(true);
		} finally {
			runTestAll = false;
		}
	}

	/**
	 * Run all tests in this package as MagicTest.
	 */
	@Test
	public void testNonMagicTests() {
		if (runTestAll) {
			return;
		}
		runTests(false);
	}

	void runTests(boolean includeMagicTests) {
		Timer t = new Timer();
		boolean success = true;

		if (includeMagicTests) {
			boolean run = runMagicTests();
			if (!run) {
				success = false;
			}
		}

		boolean run = runNonMagicTests();
		if (!run) {
			success = false;
		}

		String time = t.elapsedString();
		if (success) {
			LOG.info("Test successful ({})", time);
		} else {
			LOG.info("Test failed ({}) - check output", time);
			throw new IllegalArgumentException();
		}
	}

	static boolean runMagicTests() {
		return MagicTest.runPackage(ReflectTools.getPackageName(ThreadTools.getCallerClass()));
	}

	/**
	 * Run all tests in this package.
	 */
	boolean runNonMagicTests() {
		boolean success = true;
		success = runJUnitTests() && success;
		success = runCompareTests() && success;
		success = runCoverageTests() && success;
		return success;
	}

	boolean runCompareTests() {
		return runBoolLog(() -> ListCompareTest.test());
	}

	boolean runCoverageTests() {
		return runBoolLog(() -> GapListTestCorrectness.testRelease());
	}

	boolean runBoolLog(ThrowingRunnable r) {
		return new RunnableExecutor().setLogException().runBool(r);
	}

	boolean runJUnitTests() {
		IList<Class<?>> guavaTests = GapList.create(
				BigListTestGuava.class,
				CollectionAsSetTestGuava.class,
				GapListTestGuava.class,
				IntObjGapListTestGuava.class,
				IntObjBigListTestGuava.class,
				Key1CollectionTestGuavaMap.class,
				KeyCollectionTestGuava.class,
				KeyCollectionTestGuavaSet.class,
				KeyListTestGuava.class,
				KeySetTestGuava.class);

		return runJUnitTests(guavaTests);
	}

	boolean runJUnitTests(IList<Class<?>> testClasses) {
		boolean success = true;
		Computer computer = new Computer();
		JUnitCore jUnitCore = new JUnitCore();
		for (Class<?> testClass : testClasses) {
			Result result = jUnitCore.run(computer, testClass);
			LOG.info("Tests {}: run {}, failures {}\n", testClass.getSimpleName(), result.getRunCount(), result.getFailureCount());
			if (result.getFailureCount() > 0) {
				success = false;
			}
		}
		return success;
	}

}
