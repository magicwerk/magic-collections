package org.magicwerk.brownies.collections.sandbox;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.magicwerk.brownies.collections.GapList;
import org.magicwerk.brownies.collections.ICollectionTools;
import org.magicwerk.brownies.collections.IList;
import org.magicwerk.brownies.collections.helper.GapLists;
import org.magicwerk.brownies.core.CheckTools;
import org.magicwerk.brownies.core.CollectionTools;
import org.magicwerk.brownies.core.collections.PivotTableCreator;
import org.magicwerk.brownies.core.files.FilePath;
import org.magicwerk.brownies.core.logback.LogbackTools;
import org.magicwerk.brownies.core.objects.Tuple;
import org.magicwerk.brownies.core.strings.StringFormatter;
import org.magicwerk.brownies.test.JavaEnvironment.JavaVersion;
import org.magicwerk.brownies.test.TestTools;
import org.magicwerk.brownies.tools.dev.jvm.HeapObserver;
import org.magicwerk.brownies.tools.dev.jvm.JmhReporter;
import org.magicwerk.brownies.tools.dev.jvm.JmhRunner;
import org.magicwerk.brownies.tools.dev.jvm.JmhRunner.Options;
import org.magicwerk.brownies.tools.dev.memory.MemoryTools;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.TearDown;
import org.openjdk.jmh.runner.RunnerException;
import org.slf4j.Logger;

/**
 * Class {@link ShowStreamPerformance} contains various JMH benchmarks for experimental stuff.
 */
public class ShowStreamPerformance {

	static final Logger LOG = LogbackTools.getConsoleLogger();

	static final int NUM_ELEMS = 1000;

	public static void main(String[] args) throws RunnerException {
		run();
	}

	static void run() {
		//runJVisualVmCountIfStreams();
		//PerformanceCountIfJmhTest.run();
		testPeformanceIterateJmhTest();
		//testPerformanceFilterMapJmhTest();
		//testListIterator();
		//testPipe();
		//testPerformancePipeJmhTest();
		//testPerformanceFlatMapJmhTest();
	}

	//

	static void runJVisualVmCountIfStreams() {
		int SIZE = 1000;
		int SECS = 300;

		List<Integer> list = IntStream.range(0, SIZE).boxed().collect(Collectors.toList());
		long start = System.nanoTime();
		long lastSecs = 0;
		while (true) {
			long t = System.nanoTime();
			long secs = (t - start) / 1_000_000_000;
			if (secs > SECS) {
				break;
			}
			if (secs != lastSecs) {
				LOG.info("{} s ({})", secs, MemoryTools.getMemoryGcInfo());
				lastSecs = secs;
			}

			Predicate<Integer> filter = i -> i % 2 == 0;
			int count = ICollectionTools.countIf(list, filter);
			//int count = (int) list.stream().filter(filter).count();
		}
	}

	//

	static void testPerformancePipeJmhTest() {
		Options opts = new Options().includeClass(PerformancePipeJmhTest.class);
		//opts.useGcProfiler();
		//opts.setWarmupIterations(1).setMeasurementIterations(1).setRunTimeSecs(2);
		JmhRunner runner = new JmhRunner();
		//runner.setBuildBrowniesTestAllJar(true);
		runner.runJmh(opts);
	}

	public static class PerformancePipeJmhTest {

		public static int SIZE;

		@State(Scope.Benchmark)
		public static class ListState {
			IList<Integer> list = IntStream.range(0, SIZE).boxed().collect(GapLists.toGapList());
		}

		//

		@Benchmark
		public Object testListIterator(ListState state) {
			ListIterator<Integer> li = state.list.listIterator();
			while (li.hasNext()) {
				Integer v = li.next();
				li.set(v + 1);
			}
			return state.list;
		}

		@Benchmark
		public Object testPipeWithAdd(ListState state) {
			return pipeWithAdd(state.list, new PipeWithAdd<Integer>() {
				@Override
				public void handle(Integer elem) {
					add(elem + 1);
				}
			});
		}

		@Benchmark
		public Object testPipe(ListState state) {
			return pipe(state.list, (l, e) -> l.add(e + 1));
		}

		@Benchmark
		public Object testStream(ListState state) {
			return state.list.stream().map(e -> e + 1).collect(Collectors.toList());
		}

		@Benchmark
		public Object testPipe2(ListState state) {
			return pipe(pipe(state.list, (l, e) -> l.add(e + 1)), (l, e) -> l.add(e + 1));
		}

		@Benchmark
		public Object testStream2(ListState state) {
			return state.list.stream().map(e -> e + 1).map(e -> e + 1).collect(Collectors.toList());
		}

		@Benchmark
		public Object testPipe3(ListState state) {
			return pipe(pipe(pipe(state.list, (l, e) -> l.add(e + 1)), (l, e) -> l.add(e + 1)), (l, e) -> l.add(e + 1));
		}

		@Benchmark
		public Object testStream3(ListState state) {
			return state.list.stream().map(e -> e + 1).map(e -> e + 1).map(e -> e + 1).collect(Collectors.toList());
		}
	}

	static void testPipe() {
		{
			IList<Integer> list = GapList.create(0, 1, 2);
			LOG.info("{}", list);
			IList<Integer> r = pipeWithAdd(list, new PipeWithAdd<Integer>() {
				@Override
				public void handle(Integer elem) {
					add(elem + 1);
				}
			});
			LOG.info("{}", r);
		}
		{
			IList<Integer> list = GapList.create(0, 1, 2);
			LOG.info("{}", list);
			IList<Integer> r = pipe(list, (l, e) -> l.add(e + 1));
			LOG.info("{}", r);
		}
	}

	static void testListIterator() {
		{
			IList<Integer> list = GapList.create();
			ListIterator<Integer> li = list.listIterator();
			li.add(0);
			LOG.info("{}", list);
		}
		{
			// Prepend and append
			IList<Integer> list = GapList.create(1);
			ListIterator<Integer> li = list.listIterator();
			Integer i = li.next();
			CheckTools.check(i == 1);
			li.previous();
			li.add(0);
			li.next();
			li.add(2);
			LOG.info("{}", list);
		}
	}

	static void testPipe2() {
		{
			IList<Integer> list = GapList.create(0, 1, 2);
			LOG.info("{}", list);
			pipe2(list, new PipeLikeIterator<Integer>() {
				@Override
				public void handle(Integer elem) {
					set(elem + 1);
				}
			});
			LOG.info("{}", list);
		}
		{
			// Prepend and append
			IList<Integer> list = GapList.create(1);
			LOG.info("{}", list);
			pipe2(list, new PipeLikeIterator<Integer>() {

				@Override
				public void handle(Integer elem) {
					prepend(0);
					append(2);
				}
			});
			LOG.info("{}", list);
		}
		{

			IList<Integer> list = GapList.create();
			LOG.info("{}", list);

			pipe2(list, new PipeLikeIterator<Integer>() {
				@Override
				public void handleEnd() {
					if (getList().isEmpty()) {
						append(0);
					}
				}

				@Override
				public void handle(Integer elem) {
				}
			});
			LOG.info("{}", list);
		}

	}

	static <T> IList<T> pipe(IList<T> list, BiConsumer<IList<T>, T> handler) {
		IList<T> result = list.crop();
		int size = list.size();
		for (int i = 0; i < size; i++) {
			T elem = list.get(i);
			handler.accept(result, elem);
		}
		return result;
	}

	static <T> IList<T> pipeWithAdd(IList<T> list, PipeWithAdd<T> pipe) {
		return pipe.pipe(list);
	}

	static class PipeWithAdd<T> {

		IList<T> list;
		IList<T> result;

		public IList<T> getList() {
			return list;
		}

		IList<T> pipe(IList<T> list) {
			this.list = list;
			this.result = list.crop();

			handleStart();
			int size = list.size();
			for (int i = 0; i < size; i++) {
				T elem = list.get(i);
				handle(elem);
			}
			handleEnd();
			return result;
		}

		/**
		 * Method {@link #handle} is called for each element in the list.
		 * 
		 * @param elem element to handle
		 */
		public void handle(T elem) {
		}

		/**
		 * Method {@link #handleStart} is called before iteration of the list starts, i.e. before the first call to {@link #handle}.
		 * If an element should be added at the head, {@link #add} may be called.
		 */
		public void handleStart() {
		}

		/**
		 * Method {@link #handleEnd} is called after iteration of the list has ended, i.e. after the last call to {@link #handle}.
		 * If an element should be added at the tail, {@link #add} may be called.
		 */
		public void handleEnd() {
		}

		/**
		 * Replace element which was passed as argument to the last call of {@link #handle}.
		 * This method is typically called by the client implementation of the overridden {@link #handle} method.
		 * 
		 * @param elem element to set
		 */
		public void add(T elem) {
			result.add(elem);
		}

	}

	static <T> void pipe2(IList<T> list, PipeLikeIterator<T> pipe) {
		pipe.pipe(list);
	}

	static class PipeLikeIterator<T> {

		IList<T> list;
		int index;

		public IList<T> getList() {
			return list;
		}

		void pipe(IList<T> list) {
			this.list = list;
			this.index = -1;

			handleStart();
			if (!list.isEmpty()) {
				index = 0;
				while (index < list.size()) {
					T elem = list.get(index);
					handle(elem);
					index++;
				}
			}
			handleEnd();
		}

		/**
		 * Method {@link #handle} is called for each element in the list.
		 * 
		 * @param elem element to handle
		 */
		public void handle(T elem) {
		}

		/**
		 * Method {@link #handleStart} is called before iteration of the list starts, i.e. before the first call to {@link #handle}.
		 * If an element should be added at the head, {@link #append} may be called (other methods will throw an exception).
		 */
		public void handleStart() {
		}

		/**
		 * Method {@link #handleEnd} is called after iteration of the list has ended, i.e. after the last call to {@link #handle}.
		 * If an element should be added at the tail, {@link #prepend} may be called (other methods will throw an exception).
		 */
		public void handleEnd() {
		}

		/**
		 * Replace element which was passed as argument to the last call of {@link #handle}.
		 * This method is typically called by the client implementation of the overridden {@link #handle} method.
		 * 
		 * @param elem element to set
		 */
		public void set(T elem) {
			list.set(index, elem);
		}

		/**
		 * Remove element which was passed as argument to the last call of {@link #handle}.
		 * This method is typically called by the client implementation of the overridden {@link #handle} method.
		 */
		public void remove() {
			list.remove(index);
			index--;
		}

		/**
		 * Add element after the element which was passed as argument to the last call of {@link #handle}.
		 * This method is typically called by the client implementation of the overridden {@link #handle} method.
		 * 
		 * @param elem element to append
		 */
		public void append(T elem) {
			list.add(index + 1, elem);
			index++;
		}

		/**
		 * Add element before the element which was passed as argument to the last call of {@link #handle}.
		 * This method is typically called by the client implementation of the overridden {@link #handle} method.
		 * 
		 * @param elem element to prepend
		 */
		public void prepend(T elem) {
			list.add(index, elem);
			index++;
		}
	}

	//

	@State(Scope.Benchmark)
	public static class PerformanceCountIfJmhTest {

		static void run() {
			Options opts = new Options();
			opts.includeClass(PerformanceCountIfJmhTest.class);
			opts.setUseGcProfiler(true);

			opts.setWarmupIterations(10);
			opts.setMeasurementIterations(10);

			opts.setJavaVersions(GapList.create(TestTools.createJdkTools(JavaVersion.JAVA_8)));
			//opts.setJavaVersion(JavaVersion.JAVA_11);
			//opts.setJavaVersion(JavaVersion.JAVA_17);

			// Use Epsilon GC (No-Op Garbage Collector)
			//opts.setJvmArgs(GapList.create("-XX:+UnlockExperimentalVMOptions", "-XX:+UseEpsilonGC"));
			// Reduce run time to avoid OOME
			//opts.setRunTimeMillis(100);

			JmhRunner runner = new JmhRunner();
			runner.setVerbose(true);
			runner.setFastMode(false);
			runner.runJmh(opts);
		}

		@Param({ "0", "1", "10", "100", "1000" })
		//@Param({ "1" })
		public static int SIZE;

		static Predicate<Integer> filter = i -> i % 2 == 0;

		@State(Scope.Benchmark)
		public static class MyState {
			List<Integer> list = IntStream.range(1, SIZE).boxed().collect(Collectors.toList());
			IList<Integer> ilist = GapList.create(list);
			Collection<Integer> coll = new HashSet<>(list);
			Integer[] arr = list.toArray(new Integer[] {});
		}

		@Benchmark
		public static int countIfStream(MyState state) {
			return (int) state.list.stream().filter(filter).count();
		}

		@Benchmark
		public static int countIfList(MyState state) {
			int count = 0;
			for (int i = 0; i < state.list.size(); i++) {
				Integer elem = state.list.get(i);
				if (filter.test(elem)) {
					count++;
				}
			}
			return count;
		}

		@Benchmark
		public static int countIfIList(MyState state) {
			return state.ilist.countIf(filter);
		}

		@Benchmark
		public static int countIfICollections(MyState state) {
			return ICollectionTools.countIf(state.ilist, filter);
		}

		@Benchmark
		public static int countIfListForEach(MyState state) {
			int count = 0;
			for (Integer elem : state.list) {
				if (filter.test(elem)) {
					count++;
				}
			}
			return count;
		}

		@Benchmark
		public static int countIfArrayFor(MyState state) {
			int count = 0;
			for (int i = 0; i < state.arr.length; i++) {
				Integer elem = state.arr[i];
				if (filter.test(elem)) {
					count++;
				}
			}
			return count;
		}

		@Benchmark
		public static int countIfArrayForEach(MyState state) {
			int count = 0;
			for (Integer elem : state.arr) {
				if (filter.test(elem)) {
					count++;
				}
			}
			return count;
		}
	}

	//

	/**
	 * Test performance of iterating over Collection/List in various ways.
	 * This test uses only code present in this class and the JDK, so it can easily be run with a different JDK. 
	 */
	static void testPeformanceIterateJmhTest() {
		//testPeformanceIterateJmhTestRun();
		testPeformanceIterateJmhTestShow();
	}

	static void testPeformanceIterateJmhTestRun() {
		testPeformanceIterateJmhTestRun(JavaVersion.JAVA_8);
		testPeformanceIterateJmhTestRun(JavaVersion.JAVA_11);
		//testPeformanceIterateJmhTestRun(JavaVersion.JAVA_17);
		//testPeformanceIterateJmhTestRun(JavaVersion.JAVA_21);
	}

	static void testPeformanceIterateJmhTestRun(JavaVersion jv) {
		Options opts = new Options();
		opts.includeClass(PerformanceIterateJmhTest.class);

		boolean profileGc = true;
		if (profileGc) {
			opts.setWarmupIterations(3);
			opts.setMeasurementIterations(1);
			opts.setUseGcProfiler(true);
		}

		FilePath file = FilePath.of(StringFormatter.format("output/performance-iter-java{}.json", jv));
		opts.setJavaVersions(GapList.create(TestTools.createJdkTools(jv)));
		opts.setResultFile(file);

		Map<String, String> jmhParams = CollectionTools.createHashMap("java", jv.getName());
		opts.setJmhParams(jmhParams);

		JmhRunner runner = new JmhRunner();
		runner.setFastMode(false);
		runner.setVerbose(true);
		runner.runJmh(opts);
	}

	static void testPeformanceIterateJmhTestShow() {
		IList<FilePath> files = GapList.create(
				FilePath.of("output/performance-iter-java8.json") //
				, FilePath.of("output/performance-iter-java11.json") //
		//,FilePath.of("output/performance-iter-java17.json")
		);

		JmhReporter sb = new JmhReporter();
		sb.setShowSecondaryMetrics(true);
		sb.setClassifierKey("java");
		sb.setFiles(files);
		sb.setConfigHtmlChartCreator(hcc -> {
			//hcc.setAddPercentageDiff(true);
			hcc.setAddPercentageDiffRound(2);
		});

		//sb.showTables();
		//sb.showCharts();

		PivotTableCreator ptc = new PivotTableCreator()
				.setColKeys(GapList.create(JmhReporter.COL_Metric, "java"))
				.setRowKeys(GapList.create("SIZE", JmhReporter.COL_Benchmark))
				.setCellKeys(GapList.create(JmhReporter.COL_Score))
				.setAddTitleRows(true);
		//.setAddFactorCol(true).setAddFactorRow(true)
		//.setFactorFormatter(new PercentFormatter<Number>(PercentType.Percent, false, 1));
		sb.showPivotTable(ptc);

	}

	/**
	 * Show performance of iteration for:
	 * - collection: for-each-loop, collection.forEach, collection.stream, collection.parallelStream
	 * - list: for-index-loop, for-each-loop, list.forEach, list.stream, list.parallelStream.
	 */
	@State(Scope.Benchmark)
	public static class PerformanceIterateJmhTest {

		//@Param({ "0", "1", "10", "100", "1000" })
		@Param({ "10", "1000" })
		public static int SIZE;

		@State(Scope.Benchmark)
		public static class MyState {
			List<String> list = IntStream.range(1, SIZE).boxed().map(String::valueOf).collect(Collectors.toList());
			Collection<String> coll = new HashSet<>(list);
			Collection<String> treeSet = new TreeSet<>(list);

			HeapObserver heapObserver = new HeapObserver().setLive(false).setHprofFile(FilePath.of("output/HeapObserverTest.hprof"));
			int iteration;

			@Setup(Level.Iteration)
			public void setupTrial() {
				//if (iteration == 9) {
				//LOG.info("setup");
				//heapObserver.start();
				//}
			}

			@TearDown(Level.Iteration)
			public void tearDown() {
				//if (iteration++ == 9) {
				//LOG.info("tearDown");
				//heapObserver.stop();
				//}
			}

			@TearDown(Level.Trial)
			public void tearDownTrial() {
				//LOG.info("tearDownTrial");
				//IList<Tuple<Integer, String>> list = heapObserver.getAllocatedInstances();
				//LOG.info("{}", list);
			}

		}

		@Benchmark
		public int test_Collection_Iterable(MyState state) {
			int count = 0;
			for (String s : state.coll) {
				count += s.length();
			}
			return count;
		}

		@Benchmark
		public int test_Collection_Iterator(MyState state) {
			int count = 0;
			for (Iterator<String> iter = state.coll.iterator(); iter.hasNext();) {
				String s = iter.next();
				count += s.length();
			}
			return count;
		}

		//@Benchmark
		public int test_TreeSet_Iterator(MyState state) {
			int count = 0;
			for (Iterator<String> iter = state.treeSet.iterator(); iter.hasNext();) {
				String s = iter.next();
				count += s.length();
			}
			return count;
		}

		//@Benchmark
		public int test_Collection_ForEach(MyState state) {
			int[] count = new int[1];
			state.coll.forEach(s -> {
				count[0] += s.length();
			});
			return count[0];
		}

		//@Benchmark
		public int test_Collection_Stream(MyState state) {
			return (int) state.coll.stream().filter(n -> n.length() > 1).count();
		}

		//@Benchmark
		public int test_Collection_ParallelStream(MyState state) {
			return (int) state.coll.parallelStream().filter(n -> n.length() > 1).count();
		}

		//@Benchmark
		public int test_List_Loop(MyState state) {
			int count = 0;
			for (int i = 0; i < state.list.size(); i++) {
				String n = state.list.get(i);
				count += n.length();
			}
			return count;
		}

		//@Benchmark
		public int test_List_Iterable(MyState state) {
			int count = 0;
			for (String n : state.list) {
				count += n.length();
			}
			return count;
		}

		//@Benchmark
		public int test_List_Iterator(MyState state) {
			int count = 0;
			for (Iterator<String> iter = state.list.iterator(); iter.hasNext();) {
				String n = iter.next();
				count += n.length();
			}
			return count;
		}

		//@Benchmark
		public int test_List_ForEach(MyState state) {
			int[] count = new int[1];
			state.list.forEach(n -> {
				count[0] += n.length();
			});
			return count[0];
		}

		//@Benchmark
		public int test_List_Stream(MyState state) {
			return (int) state.list.stream().filter(n -> n.length() > 1).count();
		}

		//@Benchmark
		public int test_List_ParallelStream(MyState state) {
			return (int) state.list.parallelStream().filter(n -> n.length() > 1).count();
		}
	}

	/**
	 * Benchmarks show strange behavior for iteration:
	 * - if iterating over a set with size 100, no memory allocation is needed
	 * - if iterating over a set with size 1000, for each iteration an instance of java.util.HashMap$KeyIterator is allocated
	 */
	@State(Scope.Benchmark)
	public static class IterateCollectionStrange {

		@State(Scope.Benchmark)
		public static class MyState {
			Collection<String> set100 = new HashSet<>();
			Collection<String> set1000 = new HashSet<>();

			public MyState() {
				for (int i = 0; i < 100; i++) {
					set100.add(String.valueOf(i));
				}
				for (int i = 0; i < 1000; i++) {
					set1000.add(String.valueOf(i));
				}
			}
		}

		@State(Scope.Benchmark)
		public static class HeapObserverState {
			boolean observe = false;
			HeapObserver heapObserver = new HeapObserver().setLive(false).setHprofFile(FilePath.of("output/HeapObserverTest.hprof"));

			@Setup(Level.Iteration)
			public void setupTrial() {
				if (observe) {
					heapObserver.start();
				}
			}

			@TearDown(Level.Iteration)
			public void tearDown() {
				if (observe) {
					heapObserver.stop();
				}
			}

			@TearDown(Level.Trial)
			public void tearDownTrial() {
				if (observe) {
					IList<Tuple<Integer, String>> list = heapObserver.getAllocatedInstances();
					LOG.info("\n{}\n", list);
				}
			}
		}

		@Benchmark
		public int test_Set_100_Iterator(MyState state, HeapObserverState hos) {
			int count = 0;
			for (Iterator<String> iter = state.set100.iterator(); iter.hasNext();) {
				String s = iter.next();
				count += s.length();
			}
			return count;
		}

		@Benchmark
		public int test_Set_1000_Iterator(MyState state, HeapObserverState hos) {
			int count = 0;
			for (Iterator<String> iter = state.set1000.iterator(); iter.hasNext();) {
				String s = iter.next();
				count += s.length();
			}
			return count;
		}

	}

	//

	static void testPerformanceFilterMapJmhTest() {
		Options opts = new Options();
		//		opts.includeClass(PerformanceFilterMapJmhTest.class);
		// "^org\\.magicwerk\\.brownies\\.collections\\.sandbox\\.CollectionsPerformance\\.PerformanceFilterMapJmhTest\\.test1_Filter_GapList"
		//opts.includeMethod(PerformanceFilterMapJmhTest.class, "test1_Filter_GapList");
		opts.includeRegex("^org\\.magicwerk\\.brownies\\.collections\\.sandbox\\.CollectionsPerformance\\.PerformanceFilterMapJmhTest\\.test0_.*");
		opts.includeRegex("^org\\.magicwerk\\.brownies\\.collections\\.sandbox\\.CollectionsPerformance\\.PerformanceFilterMapJmhTest\\.test1_.*");
		//opts.setUseGcProfiler(true);
		JmhRunner runner = new JmhRunner();
		//runner.setBuildBrowniesTestAllJar(true);
		runner.runJmh(opts);
	}

	@State(Scope.Benchmark)
	public static class PerformanceFilterMapJmhTest {

		//@Param({ "1", "5", "10", "50", "100", "500" })
		@Param({ "10" })
		public static int SIZE;

		@State(Scope.Benchmark)
		public static class ListState {
			IList<Integer> list = IntStream.range(1, SIZE).boxed().collect(GapLists.toGapList());
		}

		Predicate<Integer> intFilter = i -> i % 2 == 0;
		Predicate<Double> doubleFilter = d -> Math.floor(d) == d;
		Function<Integer, Double> intDoubleMapper = i -> (double) i;

		// Contains

		@Benchmark
		public Object test0_Contains_GapList(ListState state) {
			return state.list.containsIf(intFilter);
		}

		@Benchmark
		public Object test0_Contains_Stream(ListState state) {
			return state.list.stream().anyMatch(intFilter);
		}

		@Benchmark
		public Object test0_Contains_ArrayList(ListState state) {
			return containsIf(state.list, intFilter);
		}

		// Find

		@Benchmark
		public Object test1_Find_GapList(ListState state) {
			return state.list.getIf(intFilter);
		}

		@Benchmark
		public Object test1_Find_Stream(ListState state) {
			return state.list.stream().filter(intFilter).findFirst().orElse(null);
		}

		@Benchmark
		public Object test1_Find_ArrayList(ListState state) {
			return getIf(state.list, intFilter);
		}

		// Count

		@Benchmark
		public Object test2_Count_GapList(ListState state) {
			return state.list.countIf(intFilter);
		}

		@Benchmark
		public Object test2_Count_Stream(ListState state) {
			return state.list.stream().filter(intFilter).count();
		}

		@Benchmark
		public Object test2_Count_ArrayList(ListState state) {
			return countIf(state.list, intFilter);
		}

		// Filter

		@Benchmark
		public Object test3_Filter_GapList(ListState state) {
			return state.list.filter(intFilter);
		}

		@Benchmark
		public Object test3_Filter_Stream(ListState state) {
			return state.list.stream().filter(intFilter).collect(Collectors.toList());
		}

		@Benchmark
		public Object test3_Filter_ArrayList(ListState state) {
			return filter(state.list, intFilter);
		}

		// Map

		@Benchmark
		public Object test4_Map_GapList(ListState state) {
			return state.list.map(intDoubleMapper);
		}

		@Benchmark
		public Object test4_Map_Stream(ListState state) {
			return state.list.stream().map(intDoubleMapper).collect(Collectors.toList());
		}

		@Benchmark
		public Object test4_Map_ArrayList(ListState state) {
			return map(state.list, intDoubleMapper);
		}

		// FilterMap

		@Benchmark
		public Object test5_FilterMap_GapList(ListState state) {
			return filterMap(state.list, intFilter, intDoubleMapper);
		}

		@Benchmark
		public Object test5_FilterMap_Stream(ListState state) {
			return state.list.stream().filter(intFilter).map(intDoubleMapper).collect(Collectors.toList());
		}

		@Benchmark
		public Object test5_FilterMap_ArrayList(ListState state) {
			return filterMap(state.list, intFilter, intDoubleMapper);
		}

		// MapFilter

		@Benchmark
		public Object test6_MapFilter_GapList(ListState state) {
			return mapFilter(state.list, intDoubleMapper, doubleFilter);
		}

		@Benchmark
		public Object test6_MapFilter_Stream(ListState state) {
			return state.list.stream().map(intDoubleMapper).filter(doubleFilter).collect(Collectors.toList());
		}

		@Benchmark
		public Object test6_MapFilter_ArrayList(ListState state) {
			return mapFilter(state.list, intDoubleMapper, doubleFilter);
		}

		//

		static <T> boolean containsIf(List<T> list, Predicate<T> filter) {
			int size = list.size();
			for (int i = 0; i < size; i++) {
				T elem = list.get(i);
				if (filter.test(elem)) {
					return true;
				}
			}
			return false;
		}

		static <T> T getIf(List<T> list, Predicate<T> filter) {
			int size = list.size();
			for (int i = 0; i < size; i++) {
				T elem = list.get(i);
				if (filter.test(elem)) {
					return elem;
				}
			}
			return null;
		}

		static <T> int countIf(List<T> list, Predicate<T> filter) {
			int count = 0;
			int size = list.size();
			for (int i = 0; i < size; i++) {
				T elem = list.get(i);
				if (filter.test(elem)) {
					count++;
				}
			}
			return count;
		}

		static <T> List<T> filter(List<T> list, Predicate<T> filter) {
			List<T> result = new ArrayList<>();
			int size = list.size();
			for (int i = 0; i < size; i++) {
				T elem = list.get(i);
				if (filter.test(elem)) {
					result.add(elem);
				}
			}
			return result;
		}

		static <T, R> List<R> map(List<T> list, Function<T, R> mapper) {
			List<R> result = new ArrayList<>();
			int size = list.size();
			for (int i = 0; i < size; i++) {
				T elem = list.get(i);
				result.add(mapper.apply(elem));
			}
			return result;
		}

		static <T, R> List<R> filterMap(List<T> list, Predicate<T> filter, Function<T, R> mapper) {
			List<R> result = new ArrayList<>();
			int size = list.size();
			for (int i = 0; i < size; i++) {
				T elem = list.get(i);
				if (filter.test(elem)) {
					result.add(mapper.apply(elem));
				}
			}
			return result;
		}

		static <T, R> List<R> mapFilter(List<T> list, Function<T, R> mapper, Predicate<R> filter) {
			List<R> result = new ArrayList<>();
			int size = list.size();
			for (int i = 0; i < size; i++) {
				T elem = list.get(i);
				R obj = mapper.apply(elem);
				if (filter.test(obj)) {
					result.add(obj);
				}
			}
			return result;
		}

	}

	//

	static void testPerformanceFlatMapJmhTest() {
		Options opts = new Options().includeClass(PerformanceFlatMapJmhTest.class);
		//opts.useGcProfiler();
		JmhRunner runner = new JmhRunner();
		//runner.setBuildBrowniesTestAllJar(true);
		runner.runJmh(opts);
	}

	@State(Scope.Benchmark)
	public static class PerformanceFlatMapJmhTest {

		@Param({ "10", "100", "1000" })
		//@Param({ "1", "5", "10", "100", "1000" })
		public static int SIZE;

		@State(Scope.Benchmark)
		public static class ListState {
			IList<Integer> list = IntStream.range(1, SIZE).boxed().collect(GapLists.toGapList());
		}

		//

		@Benchmark
		public Object testFlatMapStream(ListState state) {
			List<Integer> r = state.list.stream().flatMap(e -> map(e).stream()).collect(Collectors.toList());
			return r;
		}

		@Benchmark
		public Object testFlatMapGapList(ListState state) {
			List<Integer> r = flatMap(state.list, e -> map(e));
			return r;
		}

		//

		@Benchmark
		public Object testReduceStream(ListState state) {
			Integer i = state.list.stream().reduce(0, Integer::sum);
			return i;
		}

		@Benchmark
		public Object testReduceGapList(ListState state) {
			Integer i = reduce(state.list, 0, Integer::sum);
			return i;
		}

		//

		@Benchmark
		public Object testFlatMapReduceStream(ListState state) {
			Integer i = state.list.stream().flatMap(e -> map(e).stream()).reduce(0, Integer::sum);
			return i;
		}

		@Benchmark
		public Object testFlatMapReduceGapList(ListState state) {
			Integer i = reduce(flatMap(state.list, e -> map(e)), 0, Integer::sum);
			return i;
		}

		//

		static IList<Integer> map(int n) {
			IList<Integer> l = GapList.create();
			for (int i = 0; i < n; i++) {
				l.add(n * n);
			}
			return l;
		}

		static <T, R> IList<R> flatMap(IList<T> list, Function<T, Collection<R>> flatMap) {
			@SuppressWarnings({ "unchecked", "rawtypes" })
			IList<R> result = (IList) list.crop();
			for (T elem : list) {
				result.addAll(flatMap.apply(elem));
			}
			return result;
		}

		static <T> T reduce(List<T> list, T identity, BinaryOperator<T> accumulator) {
			T result = identity;
			for (T element : list) {
				result = accumulator.apply(result, element);
			}
			return result;
		}

	}

	//

	static void testPerformanceIterationJmh() {
		Options opts = new Options().includeClass(PerformanceIterationJmhTest.class);
		new JmhRunner().runJmh(opts);
	}

	public static class PerformanceIterationJmhTest {

		// State is shared across all invocations of same benchmark
		@State(Scope.Benchmark)
		public static class ListState {
			List<Integer> list = new ArrayList<>();

			public ListState() {
				for (int i = 0; i < NUM_ELEMS; i++) {
					list.add(i);
				}
			}
		}

		@State(Scope.Benchmark)
		public static class CollectionState {
			Collection<Integer> list = new HashSet<>();

			public CollectionState() {
				for (int i = 0; i < NUM_ELEMS; i++) {
					list.add(i);
				}
			}
		}

		// -- Collection

		// Stream: base line
		@Benchmark
		public int testCollectionStream(CollectionState state) {
			int count = (int) state.list.stream().filter(n -> n % 2 == 0).count();
			return count;
		}

		@Benchmark
		public int testCollectionStreamParallel(CollectionState state) {
			int count = (int) state.list.parallelStream().filter(n -> n % 2 == 0).count();
			return count;
		}

		// For-loop: faster than stream
		@Benchmark
		public int testCollectionIterate(CollectionState state) {
			int count = 0;
			for (int n : state.list) {
				if (n % 2 == 0) {
					count++;
				}
			}
			return count;
		}

		//

		@Benchmark
		public int testErrorCollectionStream(CollectionState state) {
			int count = (int) state.list.stream().filter(n -> {
				if (true) {
					throw new IllegalArgumentException();
				}
				return true;
			}).count();
			return count;

		}

		@Benchmark
		public int testErrorCollectionIterate(CollectionState state) {
			int count = 0;
			for (int n : state.list) {
				if (true) {
					throw new IllegalArgumentException();
				}
			}
			return count;
		}

		// -- List

		// For-loop: quite slow, as an iterator is involved
		@Benchmark
		public int testListIterate(ListState state) {
			int count = 0;
			for (int n : state.list) {
				if (n % 2 == 0) {
					count++;
				}
			}
			return count;
		}

		// Stream: Faster than the for-loop, uses array index
		@Benchmark
		public int testListStream(ListState state) {
			int count = (int) state.list.stream().filter(n -> n % 2 == 0).count();
			return count;
		}

		// Faster than stream, no iterator, but size determined in each loop
		@Benchmark
		public int testListIndexed(ListState state) {
			int count = 0;
			for (int i = 0; i < state.list.size(); i++) {
				int n = state.list.get(i);
				if (n % 2 == 0) {
					count++;
				}
			}
			return count;
		}

		// Fastest, size just determined once
		@Benchmark
		public int test2ListIndexedSized(ListState state) {
			int count = 0;
			int size = state.list.size();
			for (int i = 0; i < size; i++) {
				int n = state.list.get(i);
				if (n % 2 == 0) {
					count++;
				}
			}
			return count;
		}

		// Sequential search is faster until 1'000 elements

		@Benchmark
		public boolean testMatch(ListState state) {
			return state.list.stream().anyMatch(n -> n == NUM_ELEMS - 1);
		}

		@Benchmark
		public boolean testMatchParallel(ListState state) {
			return state.list.parallelStream().anyMatch(n -> n == NUM_ELEMS - 1);
		}

	}
}
