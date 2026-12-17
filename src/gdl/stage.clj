(ns gdl.stage)

(defprotocol Stage
  (hit [stage x y])
  (act! [stage])
  (draw! [stage]))
