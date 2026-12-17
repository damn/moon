(ns gdl.stage)

(defprotocol Stage
  (viewport [stage])
  (root [stage])
  (hit [stage x y])
  (act! [stage])
  (draw! [stage]))
