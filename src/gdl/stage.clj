(ns gdl.stage)

(defprotocol Stage
  (root [stage])
  (hit [stage x y])
  (act! [stage])
  (draw! [stage]))
