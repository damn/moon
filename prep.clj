(let [src (java.io.File. "java/clojure/RayCaster.java")
      dest (doto (java.io.File. "classes") .mkdirs)
      javac (javax.tools.ToolProvider/getSystemJavaCompiler)]
  (when-not javac
    (binding [*out* *err*]
      (println "Need a JDK with javac to compile RayCaster."))
    (System/exit 1))
  (let [fm (.getStandardFileManager javac nil nil nil)
        units (.getJavaFileObjectsFromFiles fm [src])
        task (.getTask javac nil fm nil ["-d" (.getPath dest)] nil units)]
    (when-not (.call task)
      (System/exit 1)))
  (println "Compiled" (.getPath src) "->" (.getPath dest)))
