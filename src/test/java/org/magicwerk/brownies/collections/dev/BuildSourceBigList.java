package org.magicwerk.brownies.collections.dev;

import org.magicwerk.brownies.collections.dev.BuildSource.Builder;
import org.magicwerk.brownies.collections.dev.BuildSource.FileBuilder;
import org.magicwerk.brownies.collections.dev.RefactorVisitor.RefactorMethod;
import org.magicwerk.brownies.core.StringTools;
import org.magicwerk.brownies.core.reflect.ClassTools;
import org.magicwerk.brownies.core.regex.RegexBuilder;
import org.magicwerk.brownies.core.strings.format.StringFormatter;
import org.magicwerk.brownies.files.FileTools;
import org.magicwerk.brownies.files.PathTools;
import org.magicwerk.brownies.files.helper.ClassFilesTools;
import org.magicwerk.brownies.javassist.sources.JavaParserTools;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;

/**
 * Create source files IntBigList, etc. out of file BigList
 * in package org.magicwerk.brownies.collections.primitive
 *
 * @author Thomas Mauch
 */
public class BuildSourceBigList extends FileBuilder {

	public BuildSourceBigList(Builder builder) {
		super(builder);
	}

	@Override
	public void build() {
		String srcClass = "org.magicwerk.brownies.collections.BigList";

		String src = readJavaFile(srcClass);
		CompilationUnit cu = readSource(src);

		visitor = new RefactorVisitor();
		addRefactor("int binarySearch", ", Comparator\\<\\? super K\\> comparator", "");
		addRefactor("int binarySearch", ", \\(Comparator\\<Object\\>\\) comparator", "");
		addRefactor(" sort", ", Comparator\\<\\? super E\\> comparator", "");

		visitor.addRefactorMethods(new RefactorMethod() {
			@Override
			public boolean match(MethodSource method) {
				return method.getName().equals("readObject");
			}

			@Override
			public boolean refactor(MethodSource method) {
				String src = method.getSource();
				src = substitute("new Object", src, "new {PRIMITIVE}");
				src = substitute(RegexBuilder.regexForLiteral("(E) ois.readObject()"), src, "ois.read{NAME}()");
				src = substitute(RegexBuilder.regexForLiteral("(E)"), src, "(int)");
				method.setSource(src);
				return false;
			}
		});
		visitor.addRefactorMethods(new RefactorMethod() {
			@Override
			public boolean match(MethodSource method) {
				return method.getName().equals("writeObject");
			}

			@Override
			public boolean refactor(MethodSource method) {
				String src = method.getSource();
				src = substitute(RegexBuilder.regexForLiteral("oos.writeObject"), src, "oos.write{NAME}");
				method.setSource(src);
				return false;
			}
		});
		visitor.addRefactorMethods(new RefactorMethod() {
			@Override
			public boolean match(MethodSource method) {
				return true;
			}

			@Override
			public boolean refactor(MethodSource method) {
				method.setSource(processMethod(method.getSource()));
				return true;
			}
		});
		visitor.addRemoveMethods("spliterator");

		src = writeSource(cu, visitor);

		src = processClass(src);
		src = applyTemplate(src);

		String typeName = applyTemplate("{NAME}BigList");
		String javaFile = typeName + ".java";

		cu = readSource(src);

		TypeDeclaration<?> type = JavaParserTools.getDeclaredType(cu, typeName);
		handleIListPrimitive(type);
		src = writeSource(cu);

		String name = applyTemplate("I{NAME}List");
		String extend = "extends " + name;
		src = src.replace(extend, extend + "Impl");
		src = src.replace("doAssign(" + name, "doAssign(" + name + "Impl");
		src = src.replace("doClone(" + name, "doClone(" + name + "Impl");
		src = src.replace(name + " doCreate", name + "Impl" + " doCreate");

		String dstFile = PathTools.getPath(
				srcDir,
				ClassFilesTools.getPathFromClass(ClassTools.getParentPackage(srcClass)),
				"primitive",
				javaFile);
		setFile(dstFile);
		setFileContent(src);
	}

	void handleIListPrimitive(TypeDeclaration<?> type) {
		javaParserRefactor.addImport(type, "org.magicwerk.brownies.collections.IList");
		javaParserRefactor.addImport(type, "org.magicwerk.brownies.collections.BigList");

		String srcGapList = ""
				+ "	@Override\r\n"
				+ "	public IList<{WRAPPER}> toIList() { \r\n"
				+ "		int size = size(); \r\n"
				+ "		IList<{WRAPPER}> list = new BigList<>(); \r\n"
				+ "		for (int i=0; i<size; i++) {\r\n"
				+ "			list.add(get(i)); \r\n"
				+ "		} \r\n"
				+ "		return list; \r\n"
				+ "	}\r\n";
		MethodDeclaration md = createMethod(srcGapList);
		type.getMembers().add(md);

		String srcObjGapList = ""
				+ "	@Override\r\n"
				+ "	public {NAME}ObjBigList asObjIList() { \r\n"
				+ "		return new {NAME}ObjBigList(this); \r\n"
				+ "	}\r\n";
		md = createMethod(srcObjGapList);
		type.getMembers().add(md);
	}

	String insertTemplate(String src) {
		String tplPath = PathTools.getPath(testDir, "org/magicwerk/brownies/collections/dev/PrimitiveList.java.tpl");
		String tplFile = FileTools.readFile().setFile(tplPath).readText();
		tplFile = StringTools.replace(tplFile, "{", "'{'");
		tplFile = StringTools.replace(tplFile, "}", "'}'");

		src = substitute("(?s)(extends I{NAME}List \\{\n)", src, "{1}" + tplFile);
		return src;
	}

	String processClass(String src) {
		src = substitute("import java.util.Dequeu;", src, "");
		src = substitute("\\<E\\>", src, "");
		src = substitute("\\<EE\\>", src, "");
		src = substitute("E\\[\\]", src, "{PRIMITIVE}[]");
		src = substitute("BigList", src, "{NAME}BigList");
		src = substitute("return null", src, "return {DEFAULT}");
		src = substitute("GapList", src, "{NAME}GapList");
		src = substitute("{NAME}GapList<T>", src, "{NAME}GapList");
		src = substitute("Block", src, "{NAME}Block");
		src = substitute("{NAME}Block<T>", src, "{NAME}Block");
		src = substitute("MergeSort", src, "{NAME}MergeSort");
		src = substitute("import org.magicwerk.brownies.collections.helper.{NAME}MergeSort;", src,
				"import org.magicwerk.brownies.collections.helper.primitive.{NAME}MergeSort;");
		src = substitute("IList", src, "I{NAME}List");
		src = substitute("(\\b)List", src, "{1}I{NAME}List");
		src = substitute("Object\\[", src, "{PRIMITIVE}[");
		src = substitute("@SuppressWarnings\\(\".*\"\\)", src, "");
		// for mappedList()
		src = substitute("{NAME}BigList\\<R\\>", src, "BigList<R>");
		src = substitute("Mapper\\<E, R\\>", src, "Mapper<{WRAPPER}, R>");
		src = substitute("import java.util.I{NAME}List;", src, "import java.util.List;");
		src = substitute("values.init\\(that.values\\);", src, "values.init(that.values.getArray(0, that.values.size()));");
		src = substitute("I{NAME}List\\<{WRAPPER}\\>", src, "I{NAME}List");

		src = substitute("{PRIMITIVE} obj", src, "Object obj");
		src = substitute("add\\(\\(E\\) obj", src, "add(({WRAPPER}) obj");
		src = substitute("Collections.binarySearch\\(\\(I{NAME}List\\) this, key\\)", src, "{NAME}BinarySearch.binarySearch(this, key, 0, size())");
		src = substitute("add\\(null\\)", src, "add({DEFAULT})");
		src = substitute("add\\(0, null\\)", src, "add(0, {DEFAULT})");
		src = substitute("BlockLen, null", src, "BlockLen, {DEFAULT}");

		// for IListable
		String base = StringFormatter.format("I{}Listable", builder.getTypeName());
		String type = StringFormatter.format("<{}>", builder.getWrapperType());
		src = substitute(base + type, src, base);

		src = substituteNested("(?s)doRemoveSelf.*?\\}", "return .*?;", src, "return null;");

		src = substitute("package org.magicwerk.brownies.collections;", src,
				"package org.magicwerk.brownies.collections.primitive;\n" +
						"import org.magicwerk.brownies.collections.helper.ArraysHelper;\n" +
						"import org.magicwerk.brownies.collections.helper.primitive.{NAME}BinarySearch;\n" +
						"import org.magicwerk.brownies.collections.GapList;\n" +
						"import org.magicwerk.brownies.collections.BigList;");

		if (false && "char".equals(BuildSourceBigList.this.builder.getPrimitiveType())) {
			String add = "   // Special string methods \r\n" +
					"\r\n" +
					"	public static CharBigList create(String str) {\r\n" +
					"		return new CharBigList(str);\r\n" +
					"	}\r\n" +
					"\r\n" +
					"	public CharBigList(String str) {\r\n" +
					"		init(str);\r\n" +
					"	}\r\n" +
					"\r\n"
					+ "	public void init(CharSequence str) {\r\n"
					+ "		int len = str.length();\r\n"
					+ "		char[] array = new char[len];\r\n"
					+ "		for (int i=0; i<len; i++) {\r\n"
					+ "			array[i] = str.charAt(i);\r\n"
					+ "		}\r\n"
					+ "		initArray(array);\r\n" // TODO array is copied twice
					+ "	}\r\n" +
					"	public void init(String str) {\r\n" +
					"		char[] array = str.toCharArray();\r\n" +
					"		initArray(array);\r\n" + // TODO array is copied twice
					"	}\r\n" +
					"\r\n";
			int pos = src.lastIndexOf('}');
			src = src.substring(0, pos) + add + src.substring(pos);
		}
		return src;
	}

	String processMethod(String src) {
		src = substitute("E ", src, "{PRIMITIVE} ");
		src = substitute("E\\[", src, "{PRIMITIVE}[");
		src = substitute("E\\.\\.\\.", src, "{PRIMITIVE}...");
		src = substitute("\\<E\\>", src, "");
		src = substitute("\\<T\\>", src, "");
		src = substitute("\\(T\\)", src, "");
		src = substitute("T\\[", src, "{PRIMITIVE}[");
		src = substitute("Collection\\<\\?\\>", src, "Collection<{WRAPPER}>");
		src = substitute("\\? extends E", src, "{WRAPPER}");
		src = substitute("Object", src, "{PRIMITIVE}");
		src = substitute("{PRIMITIVE} clone", src, "Object clone");
		src = substitute("int clone", src, "Object clone");
		src = substitute("equals\\({PRIMITIVE} obj\\)", src, "equals(Object obj)");
		src = substitute("int\\[\\] newValues = 0", src, "{PRIMITIVE}[] newValues = null");
		src = substitute("Collection\\<\\? extends E\\>", src, "Collection<{WRAPPER}>");
		src = substitute(", comparator", src, "");
		src = substitute(", Comparator\\<\\? super K\\> comparator", src, "");
		src = substitute("\\<K\\>", src, "");
		src = substitute("K key", src, "{PRIMITIVE} key");
		src = substitute("Arrays\\.sort", src, "ArraysHelper.sort");
		src = substitute("Arrays\\.bin", src, "ArraysHelper.bin");
		src = substitute("if \\(elems != {DEFAULT}\\)", src, "if (elems != null)");
		src = substitute("if \\(elems != \\({PRIMITIVE}\\) 0\\)", src, "if (elems != null)");
		// return new BooleanBigList<>(false, null);
		src = substitute("\\<\\>\\(false, null\\)", src, "(false, null)");
		return src;
	}

}
