(ns quest.cyberdungeon.vim.rc)

(defn generate-vimrc-syntax-keywords [namesyms]
  (str 
    "let g:clojure_syntax_keywords = {" 
    "\n"

    "\\ 'clojureFunc':"  
    "\n"

    "\\ ["
    "\n"

    (apply str (interpose "\n" 
                          (map (fn [namesym]
                                 (str "\\ \"" (str namesym) "\",")) namesyms)))


    "\n"
    "\\ ]"

    "\n"
    "\\ }"))

(comment

  (spit "rslt" (generate-vimrc-syntax-keywords '(bloodcaves1 create-skill-icon fullscreen-supported?)))

  (= (generate-vimrc-syntax-keywords '(bloodcaves1 create-skill-icon fullscreen-supported?))
     "\\ 'clojureFunc': [\"bloodcaves1\", \"create-skill-icon\", \"fullscreen-supported?\"]")

  (count (keys (ns-interns *ns*)))
  ; 1253 too many it doesnt work lets split

  (let [ns-syms (take 10 (keys (ns-interns *ns*)))]
    (println "Found " (count ns-syms) "ns-syms.")
    (spit "rslt" (generate-vimrc-syntax-keywords ns-syms)))

  (let [ns-syms (keys (ns-interns *ns*))]
    (println "Found " (count ns-syms) "ns-syms.")
    (spit "rslt" (generate-vimrc-syntax-keywords ns-syms)))

  )
