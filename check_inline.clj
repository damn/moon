

(comment
  (require '[clojure.set :as set])
  (let [ns-a 'game 
        ns-b 'com.github.damn.gdl]
    (require ns-a)
    (require ns-b)
    (set/intersection (set (keys (ns-interns ns-a)))
                      (set (keys (ns-interns ns-b)))))
  ; get-stage only.
  
  )
