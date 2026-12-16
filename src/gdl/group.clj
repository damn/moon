(ns gdl.group)

(defprotocol Group
  (add-actor! [_ actor])
  (find-actor [_ actor-name])
  (children [_])
  (clear-children! [_]))
