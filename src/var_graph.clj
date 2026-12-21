(ns var-graph
  "Var-to-var dependency graph for a single Clojure namespace file (Graphviz).

  Counts def, defn, defn-, defmacro, defrecord, defprotocol, and deftype.
  A top-level form must be ns, comment, declare, a string, a plain call, one of
  those defs, or a let whose body is only defs. Anything else is an error.
  A top-level form whose name starts with def and is not one of those is an error.
  defrecord and deftype method bodies are references from the type.

  Form heads are walked from form-schema, the Clojure subset this project uses.
  A macro that is not in that schema throws. An unqualified symbol that is not
  a local, a var, a refer, an import, or clojure.core throws. The graph is not
  returned when either check fails.

  Roles (local vars only):
  - entry: nothing else in the file depends on it — warm fill
  - leaf: calls no other local vars — cool fill
  - isolated: both entry and leaf — purple fill
  - middle: everything else — unfilled

  Usage (from repo root):

      lein run -m var-graph
      lein run -m var-graph src/code.clj
      lein run -m var-graph src/code.clj target/code-vars
      lein run -m var-graph --src
      lein run -m var-graph --src src target/src-vars

  --src reads every .clj file under the directory (default src). Nodes are
  laid out by their edges, with no namespace boxes. Edges follow defs in
  that file and :refer / alias calls into other namespaces under the directory.

  Writes <out>.{dot,png,svg}."
  (:require [clojure.java.io :as io]
            [clojure.java.shell :as sh]
            [clojure.set :as set]
            [clojure.string :as str]
            [clojure.tools.reader :as reader]
            [clojure.tools.reader.reader-types :as rt]))

(def ^:private colors
  {:entry "#F5C6A5"
   :leaf "#A8D4E6"
   :isolated "#D4B5E8"
   :middle "#F4F4F4"})

(def ^:private default-file
  "src/code.clj")

(def ^:private default-out-dir
  "target")

(def ^:private def-ops
  #{'def 'defn 'defn- 'defmacro 'defrecord 'defprotocol 'deftype})

(defn- def-form?
  "True when `op` is an unqualified symbol whose name starts with def."
  [op]
  (and (symbol? op)
       (nil? (namespace op))
       (str/starts-with? (name op) "def")))

(def ^:private form-schema
  "How to walk a form head. A macro missing from this map throws.
   The map is the Clojure this project uses, not the whole language."
  (assoc
   {'let :bindings
   'let* :bindings
   'loop :bindings
   'loop* :bindings
   'binding :bindings
   'with-local-vars :bindings
   'if-let :bindings
   'when-let :bindings
   'if-some :bindings
   'when-some :bindings
   'for :bindings
   'doseq :bindings
   'dotimes :bindings
   'with-open :bindings
   'fn :fn
   'fn* :fn
   'quote :ignore
   'var :ignore
   'comment :ignore
   'proxy :ignore
   'declare :ignore
   'case :case
   'catch :catch
   'letfn :letfn
   'reify :reify
   'areduce :areduce
   ;; [window local config & body]. The local is the call site's name.
   'with-init :with-init
   ;; [window params-map & body]. The window symbol is a local for the body.
   'with-window :with-window
   ;; [soundify! sounds] & body. soundify! is a local. sounds is the init.
   'with-audio :bindings
   ;; [& body]. The body runs inside one ImGui context.
   'with-context :call
   'unquote :unquote
   'unquote-splicing :unquote
   'syntax-quote :syntax-quote
   'defn :defn
   'defn- :defn
   'defmacro :defn
   '-> :call
   '->> :call
   'and :call
   'assert :call
   'cond :call
   'cond-> :call
   'do :call
   'doto :call
   'if :call
   'if-not :call
   'locking :call
   'or :call
   'recur :call
   'set! :call
   'some-> :call
   'throw :call
   'try :call
   'finally :call
   'vswap! :call
   'when :call
   'when-not :call
   'while :call
   'with-out-str :call
   'with-window! :call
   'with-style-color! :call
   ;; [body] uses glfw/error-callback. [callback & body] takes an expression, not a local.
   'with-error-callback :call
   'def :call
   'new :new}
   '. :dot))

(def ^:private binding-ops
  "Ops whose next form is a binding vector (or seq of binding vectors)."
  (into #{}
        (keep (fn [[sym strategy]]
                (when (= strategy :bindings) sym)))
        form-schema))

(def ^:private modifier-binding-ops
  "for and doseq accept :let, :when, and :while among the pairs."
  #{'for 'doseq})

(def ^:private special-form-names
  #{"if" "do" "let*" "loop*" "fn*" "try" "catch" "finally" "throw" "recur"
    "set!" "new" "." "def" "var" "quote" "monitor-enter" "monitor-exit"
    "unquote" "unquote-splicing" "syntax-quote"})

(def ^:private core-public-names
  (into #{} (map (fn [[sym _var]] (name sym))) (ns-publics 'clojure.core)))

(def ^:private core-macro-names
  (into #{}
        (keep (fn [[sym v]]
                (when (:macro (meta v))
                  (symbol (name sym)))))
        (ns-publics 'clojure.core)))

(def ^:private java-lang-classes
  (atom #{}))

(def ^:private java-lang-misses
  (atom #{}))

(defn- java-lang-class?
  "True for a simple name that is a java.lang class. Never loads project classes."
  [sym]
  (let [n (name sym)]
    (or (contains? @java-lang-classes n)
        (and (not (contains? @java-lang-misses n))
             (boolean
              (when (and (seq n) (Character/isUpperCase ^char (.charAt n 0)))
                (if (try
                      (Class/forName (str "java.lang." n))
                      true
                      (catch ClassNotFoundException _ false))
                  (do (swap! java-lang-classes conj n) true)
                  (do (swap! java-lang-misses conj n) false))))))))

(defn- schema-sym
  "Strip only clojure.core/ so unquote and let match the schema. Other
   namespaces stay qualified and are not treated as project forms."
  [op]
  (when (symbol? op)
    (if (= (namespace op) "clojure.core")
      (symbol (name op))
      op)))

(defn- anon-arg?
  [sym]
  (let [n (name sym)]
    (or (= n "&")
        (some? (re-matches #"%&|%\d*" n)))))

(defn- class-or-ctor?
  "Dotted class names, .method calls, and Class. constructors."
  [sym]
  (let [n (name sym)]
    (or (str/starts-with? n ".")
        (str/ends-with? n ".")
        (str/includes? n "."))))

(defn- known-symbol?
  [sym ctx]
  (or (contains? (:bare ctx) (name sym))
      (class-or-ctor? sym)
      (anon-arg? sym)
      (java-lang-class? sym)))

(defn- loc
  [form ctx]
  (merge {:file (:file ctx)}
         (select-keys (meta form) [:line :column])))

(defn- escape-id
  [s]
  (str/replace (str s) "\"" "\\\""))

(defn- form-name
  [form]
  (when (seq? form)
    (let [op (first form)]
      (cond
        (contains? def-ops op)
        (let [n (second form)]
          (if (symbol? n)
            (name n)
            (throw (ex-info (str "Expected a name symbol after " op)
                            {:op op :name n}))))

        (def-form? op)
        (throw (ex-info (str "Unhandled def form: " op)
                        {:op op}))

        :else nil))))

(defn- preserve-syntax-quotes
  "Keep ` as (syntax-quote ...), so a macro template is still a let or a call.
   Backticks inside strings, comments, and character literals stay put."
  [^String s]
  (let [sb (StringBuilder. (.length s))
        n (.length s)]
    (loop [i 0 state :code]
      (if (>= i n)
        (str sb)
        (let [c (.charAt s i)]
          (case state
            :code
            (cond
              (= c \;)
              (do (.append sb c) (recur (inc i) :line))

              (= c \")
              (do (.append sb c) (recur (inc i) :string))

              (and (= c \\) (< (inc i) n))
              (do (.append sb c)
                  (.append sb (.charAt s (inc i)))
                  (recur (+ i 2) :code))

              (= c \`)
              (do (.append sb "#sq ")
                  (recur (inc i) :code))

              :else
              (do (.append sb c) (recur (inc i) :code)))

            :line
            (do (.append sb c)
                (recur (inc i) (if (= c \newline) :code :line)))

            :string
            (cond
              (and (= c \\) (< (inc i) n))
              (do (.append sb c)
                  (.append sb (.charAt s (inc i)))
                  (recur (+ i 2) :string))

              (= c \")
              (do (.append sb c) (recur (inc i) :code))

              :else
              (do (.append sb c) (recur (inc i) :string)))))))))

(defn- read-top-level-forms
  [file]
  (let [path (.getPath (io/file file))
        text (preserve-syntax-quotes (slurp file))
        pbr (rt/indexing-push-back-reader
             (java.io.PushbackReader. (java.io.StringReader. text))
             2
             path)
        opts {:eof ::eof
              :read-cond :allow
              :features #{:clj}}]
    (binding [reader/*alias-map* (fn [_alias] 'unknown)
              reader/*data-readers* (assoc reader/*data-readers* 'sq
                                           (fn [form] (list 'syntax-quote form)))
              *ns* (create-ns 'var-graph.scratch)]
      (loop [acc []]
        (let [form (reader/read opts pbr)]
          (if (= form ::eof)
            acc
            (recur (conj acc form))))))))

(defn- pattern-names
  "Symbol names bound by a pattern. {:keys [:strs :syms]} keep their vectors.
   {name key} binds name. :as binds its symbol. :or defaults are not names."
  [pattern]
  (let [acc (atom #{})]
    (letfn [(collect! [x]
              (cond
                (symbol? x)
                (when-not (or (= x '&)
                              (str/starts-with? (name x) "|"))
                  (swap! acc conj (name x)))

                (map? x)
                (doseq [[k v] x]
                  (cond
                    (#{:keys :strs :syms :as} k) (collect! v)
                    (= k :or) nil
                    ;; {pattern lookup-key}, including {[v mx] :value}.
                    (or (symbol? k) (vector? k) (map? k)) (collect! k)
                    :else (collect! v)))

                (vector? x) (doseq [v x] (collect! v))
                (seq? x) (doseq [v x] (collect! v))))]
      (collect! pattern)
      @acc)))

(defn- binding-names
  "Names bound by a binding vector. for and doseq also contribute :let names."
  ([bindings]
   (binding-names bindings false))
  ([bindings modifiers?]
   (when-not (vector? bindings)
     (throw (ex-info "Expected a binding vector" {:bindings bindings})))
   (loop [remaining (seq bindings)
          acc #{}]
     (cond
       (or (nil? remaining) (empty? remaining))
       acc

       (< (count remaining) 2)
       (throw (ex-info "Expected an even binding vector" {:bindings bindings}))

       :else
       (let [b (first remaining)
             init (second remaining)]
         (cond
           (and modifiers? (= b :let))
           (recur (drop 2 remaining) (into acc (binding-names init false)))

           (and modifiers? (#{:when :while} b))
           (recur (drop 2 remaining) acc)

           (and modifiers? (keyword? b))
           (throw (ex-info (str "Unknown binding modifier: " b)
                           {:modifier b}))

           :else
           (recur (drop 2 remaining) (into acc (pattern-names b)))))))))

(defn- private-var?
  [form]
  (or (= 'defn- (first form))
      (:private (meta (second form)))))

(defn- assert-top-level!
  "Top-level forms are ns, comment, declare, a string, a handled def, or a let of defs."
  [form]
  (cond
    (string? form)
    nil

    (and (seq? form) (= 'ns (first form)))
    nil

    (and (seq? form) (= 'comment (first form)))
    nil

    (and (seq? form) (= 'declare (first form)))
    (when-not (every? symbol? (rest form))
      (throw (ex-info "Expected symbols in declare" {:form form})))

    (form-name form)
    nil

    (and (seq? form) (= 'let (first form)))
    (do
      (when-not (vector? (second form))
        (throw (ex-info "Expected a binding vector after let" {:form form})))
      (when-not (seq (drop 2 form))
        (throw (ex-info "Expected a def form in a top-level let" {:form form})))
      (when-not (every? form-name (drop 2 form))
        (throw (ex-info "Expected only def forms in a top-level let" {:form form}))))

    ;; A call, such as clojure.tools.namespace.repl/disable-reload!, defines no var.
    (and (seq? form)
         (symbol? (first form))
         (not (contains? binding-ops (first form)))
         (not (contains? '#{fn fn* try do if if-not} (first form))))
    nil

    (seq? form)
    (throw (ex-info (str "Unrecognized top-level form: " (first form))
                    {:op (first form)}))

    :else
    (throw (ex-info (str "Unrecognized top-level form: " form) {:form form}))))

(defn- scope-defs
  "Def maps in one top-level form. A let that wraps defs still contributes
   those defs, and remembers the let's binding names."
  [form]
  (assert-top-level! form)
  (cond
    (form-name form)
    [{:name (form-name form)
      :private? (private-var? form)
      :form form
      :locals #{}}]

    (and (seq? form) (= 'let (first form)))
    (let [locals (binding-names (second form))
          init-form (list 'let (second form))]
      (map (fn [inner]
             {:name (form-name inner)
              :private? (private-var? inner)
              :form inner
              :locals locals
              :init-form init-form})
           (drop 2 form)))

    :else
    ()))

(defn- fn-arg-names
  "Names bound by an fn/defn arg vector, including destructuring."
  [argvec]
  (if (vector? argvec)
    (pattern-names argvec)
    #{}))

(defn- local-refs-in
  "Collect symbol names referenced in `form`, excluding `shadowed` locals
   and ignoring binding/arg introduction sites.

   Unqualified refs are bare names. Qualified refs are \"ns/name\" strings.
   A single-file graph only keeps bare names that match vars in that file.
   An unknown unqualified symbol or a macro missing from form-schema throws."
  [form shadowed ctx]
  (let [refs (atom #{})]
    (letfn [            (walk-form [f locals]
              (cond
                (symbol? f)
                (cond
                  (and (namespace f)
                       (not (str/ends-with? (name f) "#")))
                  (swap! refs conj (str (namespace f) "/" (name f)))

                  (or (contains? locals (name f))
                      (str/ends-with? (name f) "#")
                      (anon-arg? f)
                      (and (nil? (namespace f))
                           (or (str/starts-with? (name f) ".")
                               (str/ends-with? (name f) "."))))
                  nil

                  (known-symbol? f ctx)
                  (swap! refs conj (name f))

                  :else
                  (throw (ex-info (str "Unknown symbol: " f)
                                  (assoc (loc f ctx) :symbol f))))

                (map? f)
                (doseq [[k v] f]
                  (walk-form k locals)
                  (walk-form v locals))

                (vector? f)
                (doseq [x f] (walk-form x locals))

                (set? f)
                (doseq [x f] (walk-form x locals))

                (seq? f)
                (walk-list f locals)))

            (walk-list [f locals]
              (let [op (first f)
                    bare (schema-sym op)
                    strategy (when (and (symbol? bare) (nil? (namespace bare)))
                               (form-schema bare))]
                (cond
                  (and (symbol? op)
                       (nil? (namespace op))
                       (contains? locals (name op)))
                  (doseq [x f] (walk-form x locals))

                  strategy
                  (walk-strategy strategy bare f locals)

                  (and (symbol? op) (= (name op) "with-window"))
                  (walk-strategy :with-window 'with-window f locals)

                  (and (symbol? bare)
                       (nil? (namespace bare))
                       (contains? (:macros ctx) bare))
                  (throw (ex-info (str "Unknown macro: " bare
                                       ". Add it to the form schema.")
                                  (assoc (loc op ctx) :macro bare)))

                  (and (symbol? op)
                       (nil? (namespace op))
                       (not (known-symbol? op ctx)))
                  (throw (ex-info (str "Unknown symbol: " op)
                                  (assoc (loc op ctx) :symbol op)))

                  :else
                  (doseq [x f] (walk-form x locals)))))

            (walk-bindings! [bindings locals modifiers?]
              (when-not (vector? bindings)
                (throw (ex-info "Expected a binding vector" {:bindings bindings})))
              (loop [remaining (seq bindings)
                     progressive locals]
                (cond
                  (or (nil? remaining) (empty? remaining))
                  progressive

                  (< (count remaining) 2)
                  (throw (ex-info "Expected an even binding vector"
                                  {:bindings bindings}))

                  :else
                  (let [b (first remaining)
                        init (second remaining)]
                    (cond
                      (and modifiers? (= b :let))
                      (do
                        (when-not (vector? init)
                          (throw (ex-info "Expected a binding vector after :let"
                                          {:let init})))
                        (recur (drop 2 remaining)
                               (walk-bindings! init progressive false)))

                      (and modifiers? (#{:when :while} b))
                      (do (walk-form init progressive)
                          (recur (drop 2 remaining) progressive))

                      (and modifiers? (keyword? b))
                      (throw (ex-info (str "Unknown binding modifier: " b)
                                      {:modifier b}))

                      :else
                      (do (walk-form init progressive)
                          (recur (drop 2 remaining)
                                 (into progressive (pattern-names b)))))))))

            (walk-fn-bodies [bodies locals]
              (doseq [body bodies]
                (when-not (and (seq? body) (vector? (first body)))
                  (throw (ex-info "Expected an arg vector in fn" {:fn body})))
                (let [more (into locals (fn-arg-names (first body)))]
                  (doseq [x (rest body)]
                    (walk-form x more)))))

            (walk-strategy [strategy bare f locals]
              (case strategy
                :ignore
                nil

                :call
                (doseq [x f] (walk-form x locals))

                :syntax-quote
                (doseq [x (rest f)] (walk-form x locals))

                :unquote
                (doseq [x (rest f)] (walk-form x locals))

                :bindings
                (let [bindings (second f)
                      new-locals (walk-bindings! bindings locals
                                                 (contains? modifier-binding-ops bare))]
                  (doseq [x (drop 2 f)]
                    (walk-form x new-locals)))

                :fn
                (let [named? (symbol? (second f))
                      locals (cond-> locals
                               named? (conj (name (second f))))
                      bodies (if named? (drop 2 f) (rest f))
                      bodies (if (vector? (first bodies))
                               (list bodies)
                               bodies)]
                  (walk-fn-bodies bodies locals))

                :defn
                (let [tail (drop 2 f)
                      tail (if (string? (first tail)) (rest tail) tail)
                      tail (if (map? (first tail)) (rest tail) tail)
                      bodies (if (vector? (first tail)) [tail] tail)]
                  (if (and (symbol? (second f))
                           (every? #(and (seq? %) (vector? (first %))) bodies))
                    (walk-fn-bodies bodies (conj locals (name (second f))))
                    (doseq [x f] (walk-form x locals))))

                :with-init
                (let [sym (nth f 2 nil)]
                  (when-not (symbol? sym)
                    (throw (ex-info "Expected a symbol binding in with-init"
                                    (assoc (loc f ctx) :with-init sym))))
                  (walk-form (first f) locals)
                  (walk-form (second f) locals)
                  (walk-form (nth f 3 nil) locals)
                  (let [locals (conj locals (name sym))]
                    (doseq [x (drop 4 f)]
                      (walk-form x locals))))

                :with-window
                (let [bindings (second f)
                      window-sym (when (vector? bindings) (first bindings))
                      params (when (vector? bindings) (second bindings))]
                  (when-not (and (vector? bindings)
                                 (= 2 (count bindings))
                                 (symbol? window-sym))
                    (throw (ex-info "Expected [window params] in with-window"
                                    (assoc (loc f ctx) :with-window bindings))))
                  (walk-form (first f) locals)
                  (walk-form params locals)
                  (let [locals (conj locals (name window-sym))]
                    (doseq [x (drop 2 f)]
                      (walk-form x locals))))

                :case
                (do
                  (walk-form (first f) locals)
                  (walk-form (second f) locals)
                  (let [clauses (drop 2 f)
                        default? (odd? (count clauses))
                        pairs (if default? (butlast clauses) clauses)]
                    (doseq [[_test result] (partition 2 pairs)]
                      (walk-form result locals))
                    (when default?
                      (walk-form (last clauses) locals))))

                :catch
                (let [cls (second f)
                      n (nth f 2 nil)]
                  (when-not (symbol? cls)
                    (throw (ex-info "Expected a class in catch"
                                    (assoc (loc f ctx) :catch cls))))
                  (when-not (symbol? n)
                    (throw (ex-info "Expected a name in catch"
                                    (assoc (loc f ctx) :catch n))))
                  (walk-form (first f) locals)
                  (walk-form cls locals)
                  (let [locals (conj locals (name n))]
                    (doseq [x (drop 3 f)]
                      (walk-form x locals))))

                :letfn
                (let [specs (second f)]
                  (when-not (vector? specs)
                    (throw (ex-info "Expected a vector of functions in letfn"
                                    (assoc (loc f ctx) :letfn specs))))
                  (walk-form (first f) locals)
                  (let [names (into locals
                                    (map (fn [spec]
                                           (when-not (and (seq? spec) (symbol? (first spec)))
                                             (throw (ex-info "Expected a named fn in letfn"
                                                             {:fn spec})))
                                           (name (first spec))))
                                    specs)]
                    (doseq [spec specs]
                      (let [tail (rest spec)
                            bodies (if (vector? (first tail)) [tail] tail)]
                        (walk-fn-bodies bodies names)))
                    (doseq [x (drop 2 f)]
                      (walk-form x names))))

                :reify
                (do
                  (walk-form (first f) locals)
                  (doseq [x (rest f)]
                    (cond
                      (symbol? x)
                      (walk-form x locals)

                      (seq? x)
                      (let [tail (rest x)
                            bodies (if (vector? (first tail)) [tail] tail)]
                        (walk-fn-bodies bodies locals))

                      :else
                      (throw (ex-info "Unrecognized reify form"
                                      (assoc (loc f ctx) :at x))))))

                :areduce
                (let [[a idx ret init expr] (rest f)]
                  (when-not (and (symbol? idx) (symbol? ret))
                    (throw (ex-info "Expected index and result names in areduce"
                                    (assoc (loc f ctx) :areduce f))))
                  (walk-form (first f) locals)
                  (walk-form a locals)
                  (let [with-idx (conj locals (name idx))]
                    (walk-form init with-idx)
                    (walk-form expr (conj with-idx (name ret)))))

                :dot
                (let [target (second f)
                      meth (nth f 2 nil)
                      args (drop 3 f)]
                  (walk-form (first f) locals)
                  (walk-form target locals)
                  (cond
                    (symbol? meth) nil
                    (seq? meth) (doseq [a (rest meth)] (walk-form a locals))
                    :else (walk-form meth locals))
                  (doseq [a args] (walk-form a locals)))

                :new
                (let [cls (second f)]
                  (when-not (symbol? cls)
                    (throw (ex-info "Expected a class in new"
                                    (assoc (loc f ctx) :new cls))))
                  (walk-form (first f) locals)
                  (walk-form cls locals)
                  (doseq [x (drop 2 f)]
                    (walk-form x locals)))

                (throw (ex-info (str "No walker for form schema strategy: " strategy)
                                {:strategy strategy :op bare}))))]
      (walk-form form shadowed)
      @refs)))

(defn- impl-methods
  "Method impls from a defrecord or deftype, after the field vector."
  [form]
  (loop [tail (drop 3 form)
         methods []]
    (cond
      (empty? tail) methods
      (or (string? (first tail)) (map? (first tail))) (recur (rest tail) methods)
      (keyword? (first tail)) (recur (drop 2 tail) methods)
      (symbol? (first tail))
      (let [[meths more] (split-with seq? (rest tail))]
        (when-not (every? #(symbol? (first %)) meths)
          (throw (ex-info (str "Unrecognized method in " (first form))
                          {:op (first form)})))
        (recur more (into methods meths)))
      :else
      (throw (ex-info (str "Unrecognized " (first form) " form")
                      {:op (first form) :at (first tail)})))))

(defn- method->fn
  "Drop the method name so the body is walked as an fn, with its args as locals."
  [method]
  (let [tail (rest method)]
    (cond
      (vector? (first tail)) (list* 'fn* (first tail) (rest tail))
      (and (seq tail) (every? seq? tail)) (cons 'fn* tail)
      :else (throw (ex-info (str "Unrecognized method impl: " (first method))
                            {:method (first method)})))))

(defn- def-body
  "Return the form(s) that constitute the body of a top-level def*."
  [form]
  (let [op (first form)]
    (case op
      def
      (last form)

      (defn defn- defmacro)
      (let [tail (drop 2 form)
            tail (if (string? (first tail)) (rest tail) tail)
            tail (if (map? (first tail)) (rest tail) tail)]
        (if (vector? (first tail))
          (list* 'fn* (first tail) (rest tail))
          (cons 'fn* tail)))

      (defrecord deftype)
      (cons 'do (map method->fn (impl-methods form)))

      defprotocol
      nil)))

(defn- def-arg-locals
  "Names bound by the def itself: fn args, or record/type fields."
  [form]
  (let [op (first form)]
    (cond
      (#{'defn 'defn- 'defmacro} op)
      (let [tail (drop 2 form)
            tail (if (string? (first tail)) (rest tail) tail)
            tail (if (map? (first tail)) (rest tail) tail)]
        (if (vector? (first tail))
          (fn-arg-names (first tail))
          (into #{} (mapcat (comp fn-arg-names first)) tail)))

      (#{'defrecord 'deftype} op)
      (let [fields (nth form 2 nil)]
        (when-not (vector? fields)
          (throw (ex-info (str "Expected a field vector in " op)
                          {:op op})))
        (fn-arg-names fields))

      :else #{})))

(defn- entry-refs
  "Refs in a def body. For a def wrapped in a let, also refs in the let
   inits, with the let's names kept as locals."
  [{:keys [form locals init-form]} ctx]
  (let [locals (into (or locals #{}) (def-arg-locals form))]
    (into (local-refs-in (def-body form) locals ctx)
          (when init-form
            (local-refs-in init-form #{} ctx)))))

(defn- clj-files
  [dir]
  (->> (file-seq (io/file dir))
       (filter (fn [^java.io.File f]
                 (and (.isFile f) (str/ends-with? (.getName f) ".clj"))))
       (sort-by (fn [^java.io.File f] (.getPath f)))))

(defn- qual-sym
  [prefix sym]
  (if prefix
    (symbol (str prefix "." (name sym)))
    sym))

(defn- libspec-entries
  "Require libspecs, including prefix lists. Each entry is
   {:ns :alias :refers} where :refers maps the local name to the source name."
  ([spec]
   (libspec-entries nil spec))
  ([prefix spec]
   (cond
     (symbol? spec)
     [{:ns (qual-sym prefix spec) :alias nil :refers {}}]

     (vector? spec)
     (let [[head & tail] spec]
       (if (and (seq tail) (not (keyword? (first tail))))
         (mapcat #(libspec-entries (qual-sym prefix head) %) tail)
         (let [opts (apply hash-map tail)
               rename (or (:rename opts) {})
               refer (:refer opts)]
           [{:ns (qual-sym prefix head)
             :alias (:as opts)
             :refers (if (vector? refer)
                       (into {}
                             (map (fn [sym]
                                    [(name (get rename sym sym)) (name sym)]))
                             refer)
                       {})}])))

     :else [])))

(defn- ns-clauses
  [ns-form]
  (when (and (seq? ns-form) (= 'ns (first ns-form)))
    (->> (drop 2 ns-form)
         (drop-while #(or (string? %) (map? %))))))

(defn- ns-requires
  [ns-form]
  (when-let [clauses (ns-clauses ns-form)]
    (mapcat #(mapcat libspec-entries (rest %))
            (filter #(and (seq? %) (= :require (first %))) clauses))))

(defn- import-simple-names
  "Simple class names from one :import spec."
  [spec]
  (cond
    (symbol? spec)
    [(name spec)]

    (sequential? spec)
    (into [] (map name) (filter symbol? (rest spec)))

    :else
    (throw (ex-info (str "Unrecognized import: " spec) {:import spec}))))

(defn- ns-import-names
  [ns-form]
  (when-let [clauses (ns-clauses ns-form)]
    (into #{}
          (mapcat #(mapcat import-simple-names (rest %)))
          (filter #(and (seq? %) (= :import (first %))) clauses))))

(defn- macro-name
  [form]
  (when (and (seq? form) (= 'defmacro (first form)) (symbol? (second form)))
    (second form)))

(defn- defined-macro-names
  "defmacro names in top-level forms, including a let that only wraps defs."
  [forms]
  (into #{}
        (mapcat (fn [form]
                  (cond
                    (macro-name form) [(macro-name form)]
                    (and (seq? form) (= 'let (first form)))
                    (keep macro-name (drop 2 form))
                    :else nil)))
        forms))

(defn- assert-macros-in-schema!
  [names]
  (let [missing (vec (remove #(contains? form-schema %) names))]
    (when (seq missing)
      (throw (ex-info (str "Project macros missing from the form schema: " missing)
                      {:macros missing})))))

(defn- protocol-method-names
  "defprotocol method names. The protocol itself is the var; the methods are calls."
  [forms]
  (letfn [(from [form]
            (when (and (seq? form) (= 'defprotocol (first form)))
              (keep (fn [x]
                      (when (and (seq? x) (symbol? (first x)))
                        (name (first x))))
                    (drop 2 form))))]
    (into #{}
          (mapcat (fn [form]
                    (concat (from form)
                            (when (and (seq? form) (= 'let (first form)))
                              (mapcat from (drop 2 form))))))
          forms)))

(defn- declared-names
  "declare introduces a var the walker may mention. It is not a graph node."
  [forms]
  (letfn [(from [form]
            (when (and (seq? form) (= 'declare (first form)))
              (map name (filter symbol? (rest form)))))]
    (into #{}
          (mapcat (fn [form]
                    (concat (from form)
                            (when (and (seq? form) (= 'let (first form)))
                              (mapcat from (drop 2 form))))))
          forms)))

(defn- factory-names
  "defrecord and deftype constructors. They are calls, not defs of their own."
  [forms]
  (letfn [(from [form]
            (when (and (seq? form) (symbol? (second form)))
              (let [n (name (second form))]
                (case (first form)
                  defrecord [(str "->" n) (str "map->" n)]
                  deftype [(str "->" n)]
                  nil))))]
    (into #{}
          (mapcat (fn [form]
                    (concat (from form)
                            (when (and (seq? form) (= 'let (first form)))
                              (mapcat from (drop 2 form))))))
          forms)))

(defn- file-ctx
  "Names the walker may see without throwing. Edges still come from refs, not
   from this set: a refer is known, and only analyze-dir turns it into an edge."
  [file forms defs macro-names]
  (let [ns-form (first (filter #(and (seq? %) (= 'ns (first %))) forms))
        requires (ns-requires ns-form)]
    {:file (str file)
     :bare (into core-public-names
                 (concat special-form-names
                         (map :name defs)
                         (factory-names forms)
                         (protocol-method-names forms)
                         (declared-names forms)
                         (mapcat (comp keys :refers) requires)
                         (ns-import-names ns-form)
                         (keep (fn [{:keys [alias]}]
                                 (when alias (name alias)))
                               requires)))
     :macros (into core-macro-names macro-names)}))

(defn- resolve-ref
  "Map one collected ref onto a namespace-qualified var, or nil."
  [ref ns-sym here alias->ns refers global]
  (if (str/includes? ref "/")
    (let [slash (str/index-of ref "/")
          ans (subs ref 0 slash)
          aname (subs ref (inc slash))
          target-ns (get alias->ns (symbol ans) (symbol ans))
          qual (str target-ns "/" aname)]
      (when (contains? global qual) qual))
    (when-let [qual (if (contains? here ref)
                      (str ns-sym "/" ref)
                      (get refers ref))]
      (when (contains? global qual) qual))))

(defn analyze-dir
  "Like analyze-file, but every .clj file under `dir`. Vars are \"ns/name\"."
  [dir]
  (let [dir-file (io/file dir)]
    (when-not (.isDirectory dir-file)
      (throw (ex-info (str "Not a directory: " dir) {:dir (str dir)})))
    (let [loaded (mapv (fn [^java.io.File file]
                         {:file file
                          :forms (read-top-level-forms file)})
                       (clj-files dir))
          macro-names (into #{} (mapcat #(defined-macro-names (:forms %))) loaded)
          _ (assert-macros-in-schema! macro-names)
          parts
          (mapv (fn [{:keys [^java.io.File file forms]}]
                  (let [ns-form (first (filter #(and (seq? %) (= 'ns (first %))) forms))
                        ns-sym (if (symbol? (second ns-form))
                                 (second ns-form)
                                 (symbol (.getName file)))
                        requires (ns-requires ns-form)
                        defs (into []
                                   (mapcat (fn [form]
                                             (map (fn [d]
                                                    (assoc d :qual (str ns-sym "/" (:name d))))
                                                  (scope-defs form))))
                                   forms)]
                    {:ns ns-sym
                     :ctx (file-ctx file forms defs macro-names)
                     :alias->ns (into {}
                                      (keep (fn [{:keys [alias ns]}]
                                              (when alias [alias ns])))
                                      requires)
                     :refers (reduce (fn [m {:keys [ns refers]}]
                                       (into m
                                             (map (fn [[local src]]
                                                    [local (str ns "/" src)]))
                                             refers))
                                     {}
                                     requires)
                     :defs defs}))
                loaded)
          flat-defs (vec (mapcat :defs parts))
          global (into #{} (map :qual) flat-defs)
          defs (mapv (fn [d]
                       {:name (:qual d)
                        :private? (:private? d)
                        :form (:form d)})
                     flat-defs)
          edges
          (into #{}
                (mapcat (fn [p]
                          (let [here (into #{} (map :name) (:defs p))]
                            (mapcat (fn [{:keys [qual] :as entry}]
                                      (let [refs (entry-refs entry (:ctx p))
                                            callees (into #{}
                                                          (keep #(resolve-ref %
                                                                              (:ns p)
                                                                              here
                                                                              (:alias->ns p)
                                                                              (:refers p)
                                                                              global))
                                                          refs)]
                                        (map (fn [c] [qual c]) (disj callees qual))))
                                    (:defs p))))
                        parts))
          deps (reduce (fn [m [from to]]
                         (update m from (fnil conj #{}) to))
                       {}
                       edges)
          dependents (reduce (fn [m [from to]]
                               (update m to (fnil conj #{}) from))
                             {}
                             edges)]
      {:file (str dir-file)
       :vars global
       :defs defs
       :edges edges
       :deps deps
       :dependents dependents})))

(defn analyze-file
  "Return {:file :vars :edges :deps} where edges are [from to] (caller->callee)."
  [file]
  (let [forms (read-top-level-forms file)
        defs (into [] (mapcat scope-defs) forms)
        macro-names (defined-macro-names forms)
        _ (assert-macros-in-schema! macro-names)
        ctx (file-ctx file forms defs macro-names)
        var-names (into #{} (map :name) defs)
        edges
        (into #{}
              (mapcat (fn [{:keys [name] :as entry}]
                        (let [refs (entry-refs entry ctx)
                              callees (set/intersection refs var-names)]
                          (map (fn [c] [name c]) (disj callees name)))))
              defs)
        deps (reduce (fn [m [from to]]
                       (update m from (fnil conj #{}) to))
                     {}
                     edges)
        dependents (reduce (fn [m [from to]]
                             (update m to (fnil conj #{}) from))
                           {}
                           edges)]
    {:file (str file)
     :vars var-names
     :defs defs
     :edges edges
     :deps deps
     :dependents dependents}))

(defn- role
  [{:keys [deps dependents]} node]
  (let [entry? (empty? (get dependents node))
        leaf? (empty? (get deps node))]
    (cond
      (and entry? leaf?) :isolated
      entry? :entry
      leaf? :leaf
      :else :middle)))

(defn- node-line
  [data node]
  (let [r (role data node)
        private? (some #(and (= (:name %) node) (:private? %)) (:defs data))
        fill (colors r)
        label (if private? (str node " (priv)") node)]
    (str "  \"" (escape-id node) "\" [label=\"" (escape-id label)
         "\", style=filled, fillcolor=\"" fill "\"];")))

(defn- edge-lines
  [data node]
  (map (fn [dep]
         (str "  \"" (escape-id node) "\" -> \"" (escape-id dep) "\";"))
       (sort (get-in data [:deps node] #{}))))

(defn- legend-lines
  []
  ["  subgraph cluster_legend {"
   "    label=\"legend\";"
   "    fontsize=10;"
   "    color=gray;"
   (str "    legend_entry [label=\"entry (no dependents)\", style=filled, fillcolor=\"" (:entry colors) "\"];")
   (str "    legend_leaf [label=\"leaf (no local deps)\", style=filled, fillcolor=\"" (:leaf colors) "\"];")
   (str "    legend_isolated [label=\"isolated (both)\", style=filled, fillcolor=\"" (:isolated colors) "\"];")
   (str "    legend_middle [label=\"middle\", style=filled, fillcolor=\"" (:middle colors) "\"];")
   "    legend_entry -> legend_leaf -> legend_isolated -> legend_middle [style=invis];"
   "  }"])

(defn graph->dot
  [data]
  (let [nodes (sort (:vars data))]
    (str/join
     "\n"
     (concat
      ["digraph {"
       "  graph[dpi=100, rankdir=LR, overlap=false, splines=true];"
       "  node[fontname=\"Monospace\", shape=box, fontsize=9];"
       "  edge[fontname=\"Monospace\", arrowsize=0.6];"
       ""]
      (legend-lines)
      [""]
      (map #(node-line data %) nodes)
      [""]
      (mapcat #(edge-lines data %) nodes)
      ["}"
       ""]))))

(defn- ensure-dir!
  [^java.io.File dir]
  (.mkdirs dir)
  dir)

(defn- run-dot!
  [dot-path out-path format]
  (let [dot-file (io/file dot-path)
        dir (.getParentFile dot-file)
        out-file (io/file out-path)
        out-name (if (= (.getParentFile out-file) dir)
                   (.getName out-file)
                   out-path)
        {:keys [exit err]} (sh/sh "dot" (str "-T" format) "-o" out-name (.getName dot-file)
                                  :dir (str dir))]
    (when-not (zero? exit)
      (throw (ex-info (str "dot failed for " out-path)
                      {:exit exit :err err :dot dot-path})))
    out-path))

(defn- write-graph!
  [data out-dir basename]
  (let [dir (ensure-dir! (io/file out-dir))
        roles (group-by #(role data %) (:vars data))
        dot-path (str (io/file dir (str basename ".dot")))
        png-path (str (io/file dir (str basename ".png")))
        svg-path (str (io/file dir (str basename ".svg")))
        counts {:total (count (:vars data))
                :edges (count (:edges data))
                :entry (count (:entry roles))
                :leaf (count (:leaf roles))
                :isolated (count (:isolated roles))
                :middle (count (:middle roles))}]
    (spit dot-path (graph->dot data))
    (run-dot! dot-path png-path "png")
    (run-dot! dot-path svg-path "svg")
    (println "Generated" png-path)
    (println "Generated" svg-path)
    (println (format "vars=%d edges=%d entry=%d leaf=%d isolated=%d middle=%d"
                     (:total counts)
                     (:edges counts)
                     (:entry counts)
                     (:leaf counts)
                     (:isolated counts)
                     (:middle counts)))
    counts))

(defn generate!
  ([]
   (generate! {}))
  ([{:keys [file out-dir basename]
     :or {file default-file
          out-dir default-out-dir}}]
   (let [data (analyze-file file)
         basename (or basename
                      (-> (io/file file)
                          (.getName)
                          (str/replace #"\.clj$" "")
                          (str "-vars")))]
     (write-graph! data out-dir basename))))

(defn generate-src!
  "Graph every .clj file under `dir` (default src)."
  ([]
   (generate-src! {}))
  ([{:keys [dir out-dir basename]
     :or {dir "src"
          out-dir default-out-dir
          basename "src-vars"}}]
   (write-graph! (analyze-dir dir) out-dir basename)))

(defn -main
  [& args]
  (if (= (first args) "--src")
    (let [[dir out] (rest args)]
      (generate-src! (cond-> {}
                       dir (assoc :dir dir)
                       out (assoc :out-dir out))))
    (let [[file out] args]
      (generate! (cond-> {}
                   file (assoc :file file)
                   out (assoc :out-dir out)))))
  (shutdown-agents)
  (System/exit 0))
