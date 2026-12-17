(ns gdl.stage)

(defprotocol Stage
  (act! [stage])
  (draw! [stage]))
