/*
 * Copyright 2026 by Thomas Mauch
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * $Id$
 */
package org.magicwerk.brownies.collections.dev;

import org.magicwerk.brownies.collections.GapList;
import org.magicwerk.brownies.collections.IList;
import org.magicwerk.brownies.core.collections.MapTree;
import org.magicwerk.brownies.core.collections.TreeTools;
import org.magicwerk.brownies.core.files.FileInfo;
import org.magicwerk.brownies.core.files.FileInfo.FileType;
import org.magicwerk.brownies.core.files.FilePath;
import org.magicwerk.brownies.core.files.FileTools;
import org.magicwerk.brownies.core.logback.LogbackTools;
import org.magicwerk.brownies.core.reflect.ClassTools;
import org.magicwerk.brownies.javassist.helper.JavaModuleConst;
import org.slf4j.Logger;

/**
 * Test of class {@link BuildManifest}.
 */
public class BuildManifestTest {

	static final Logger LOG = LogbackTools.getConsoleLogger();

	public static void main(String[] args) {
		new BuildManifestTest().run();
	}

	void run() {
		testBuildManifest();
	}

	public void testBuildManifest() {
		FilePath dir = FilePath.of(JavaModuleConst.JAVA_SOURCE_DIR);
		BuildManifest bm = new BuildManifest();
		IList<String> pkgs = bm.getNonEmptyPackages(dir);
		LOG.info("{}", pkgs);
	}

	// This is the original version of BuildManifest.getNonEmptyPackages() which cannot be used currently due to classpath problems:
	// java.lang.NoSuchMethodError: org.magicwerk.brownies.collections.Key1List$Builder.withKey1Map(Ljava/util/function/Function;)Lorg/magicwerk/brownies/collections/Key1List$Builder;
	IList<String> getNonEmptyPackages(FilePath dir) {
		MapTree<String, FileInfo> tree = FileTools.listFiles().setDir(dir).setRecursive(true).setEnterFilter(fi -> !fi.getName().equals(BuildManifest.META_INF))
				.listTree();
		IList<String> pkgs = GapList.create();
		TreeTools.traverse(tree, n -> {
			FileInfo fi = n.getValue();
			if (fi.getType() != FileType.DIRECTORY) {
				return;
			}

			if (n.getChildValues().containsIf(f -> f.getType() == FileType.FILE)) {
				FilePath fp = fi.getPath();
				fp = dir.relativize(fp);
				String pkg = ClassTools.getClassFromPath(fp.getPath());
				pkgs.add(pkg);
			}
		});
		return pkgs;
	}

}
