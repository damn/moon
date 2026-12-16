(ns gdl.stage)

(defprotocol Stage
  (add-actor! [stage actor])
  (viewport [stage])
  (root [stage])
  (hit [stage x y])
  (act! [stage])
  (draw! [stage]))
