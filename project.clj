(defproject moon "-SNAPSHOT"
  :repositories [["jitpack" "https://jitpack.io"]]
  :dependencies [
                 [com.badlogicgames.gdx/gdx "1.14.2"]
                 [com.badlogicgames.gdx/gdx-backend-lwjgl3 "1.14.2"]
                 [com.badlogicgames.gdx/gdx-platform "1.14.2" :classifier "natives-desktop"]
                 [com.badlogicgames.gdx/gdx-freetype "1.14.2"]
                 [com.badlogicgames.gdx/gdx-freetype-platform "1.14.2" :classifier "natives-desktop"]
                 [space.earlygrey/shapedrawer "2.6.0"]
                 [com.github.cdorrat/reduce-fsm "fe1c914d68"]
                 [fr.reuz/qrecord "0.1.0"]
                 [metosin/malli "0.13.0"]
                 [org.clj-commons/pretty "3.2.0"]
                 [org.clojure/clojure "1.12.0"]
                 ; development only
                 [nrepl "0.9.0"]
                 [org.clojure/tools.namespace "1.3.0"]
                 ]
  :java-source-paths ["java"]
  :source-paths ["src"]
  :resource-paths [
                   "resources/" 
                   "wav/"
                   ]
  :aliases {
            "game"      ["run" "-m" "loop" "((requiring-resolve 'com.github.damn.gdl/game!))"]
            "levelgen"  ["run" "-m" "loop" "((requiring-resolve 'com.github.damn.gdl/levelgen!))"]
            "editor"    ["run" "-m" "loop" "((requiring-resolve 'com.github.damn.gdl/editor!))"]
            "draw-text" ["run" "-m" "loop" "((requiring-resolve 'com.github.damn.gdl/draw-text-demo!))"]
            "smoke"     ["run" "-m" "loop" "((requiring-resolve 'com.github.damn.gdl/smoke-test))"]
            }
  :plugins [[lein-hiera "2.0.0"]
            [lein-codox "0.10.8"]]
  :target-path "target/%s/" ; https://stackoverflow.com/questions/44246924/clojure-tools-namespace-refresh-fails-with-no-namespace-foo
  :jvm-opts ~(into ["-Xms256m"
                    "-Xmx256m"
                    "-Dvisualvm.display.name=CDQ"
                    ;"-Dorg.lwjgl.system.allocator=system"
                    "-XX:-OmitStackTraceInFastThrow"]
                   (when (re-find #"(?i)mac" (System/getProperty "os.name" ""))
                     ["-XstartOnFirstThread"]))
  :codox {:source-uri "https://github.com/damn/moon/blob/main/{filepath}#L{line}"
          :metadata {:doc/format :markdown}}
  :global-vars {*warn-on-reflection* true
                ;*unchecked-math* :warn-on-boxed
                ;*assert* false
                *print-level* 3}
  :profiles {:uberjar {:aot [game]}}
  :uberjar-name "moon.jar"
  :main game)
