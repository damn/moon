;; Rank top-level Clojure forms by line count.
;;
;; Usage (from repo root):
;;   lein run -m clojure.main scripts/longest_forms.clj
;;   lein run -m clojure.main scripts/longest_forms.clj src 40
;;   lein run -m clojure.main scripts/longest_forms.clj src 20 --min 50
;;
;; Args: [DIR] [N] [--min MIN-LOC]
;;   DIR      directory to scan (default: src)
;;   N        how many to print (default: 30)
;;   --min N  only show forms with at least N lines

(require '[clojure.java.io :as io]
         '[clojure.tools.reader :as reader]
         '[clojure.tools.reader.reader-types :as rt])

(defn- clj-files
  [dir]
  (->> (file-seq (io/file dir))
       (filter #(and (.isFile %)
                     (re-find #"\.clj[cs]?$" (.getName %))))
       (sort-by #(.getPath %))))

(defn- form-name
  "Best-effort name for a top-level form (KIND column already shows op)."
  [form]
  (when (seq? form)
    (let [[op a b] form]
      (cond
        (#{'ns 'in-ns} op) (str a)
        (#{'def 'defn 'defn- 'defmacro 'defmacro- 'defmulti
           'defonce 'defprotocol 'defrecord 'deftype 'definterface} op)
        (str a)
        (= op 'defmethod) (str a " " b)
        :else (pr-str (take 2 form))))))

(defn- form-kind
  [form]
  (when (seq? form)
    (str (first form))))

(defn- read-top-level-forms
  "Return [{:file :start :end :loc :kind :name} ...] for FILE."
  [file]
  (with-open [rdr (io/reader file)]
    (let [path (.getPath file)
          pbr (rt/indexing-push-back-reader
               (java.io.PushbackReader. rdr)
               2
               path)
          opts {:eof ::eof
                :read-cond :allow
                :features #{:clj}}]
      ;; Alias lookup for #:foo{} maps — unknown aliases are fine for LOC.
      (binding [reader/*alias-map* (fn [_alias] 'unknown)
                *ns* (create-ns 'longest-forms.scratch)]
        (loop [acc []]
          (let [start-line (rt/get-line-number pbr)
                form (try
                       (reader/read opts pbr)
                       (catch Throwable e
                         (binding [*out* *err*]
                           (println "WARN skip after line" start-line "in" path ":"
                                    (.getMessage e)))
                         ::error))]
            (cond
              (= form ::eof) acc
              (= form ::error) (recur acc)
              :else
              (let [;; Reader sits just past the form's last char.
                    end-line (max start-line (rt/get-line-number pbr))
                    loc (inc (- end-line start-line))]
                (recur (conj acc {:file path
                                  :start start-line
                                  :end end-line
                                  :loc loc
                                  :kind (form-kind form)
                                  :name (or (form-name form)
                                            (pr-str form))}))))))))))

(defn- parse-args
  [args]
  (loop [args args
         m {:dir "src" :n 30 :min 1}]
    (cond
      (empty? args) m
      (= "--min" (first args))
      (recur (nnext args) (assoc m :min (Long/parseLong (second args))))
      (re-matches #"\d+" (first args))
      (recur (next args) (assoc m :n (Long/parseLong (first args))))
      :else
      (recur (next args) (assoc m :dir (first args))))))

(defn -main
  [& args]
  (let [{:keys [dir n min]} (parse-args args)
        files (clj-files dir)
        forms (->> files
                   (mapcat read-top-level-forms)
                   (filter #(>= (:loc %) min))
                   (sort-by (comp - :loc))
                   (take n))]
    (printf "%4s  %6s  %-12s  %s\n" "LOC" "LINE" "KIND" "NAME @ FILE")
    (println (apply str (repeat 72 \-)))
    (doseq [{:keys [loc start kind name file]} forms]
      (printf "%4d  %6d  %-12s  %s\n"
              loc start (or kind "?")
              (str name "  (" file ")")))
    (println)
    (println "Scanned" (count files) "files under" dir
             "| showing top" (count forms)
             (str "(min " min " LOC)"))))

(apply -main *command-line-args*)
