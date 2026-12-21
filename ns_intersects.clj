(comment
  (require '[clojure.set :as set])
  (set/intersection (set (keys (ns-interns 'game)))
                    (set (keys (ns-interns *ns*))))
  (count (keys (ns-interns 'game)))
  
  (count (keys (ns-interns *ns*)))
  )
