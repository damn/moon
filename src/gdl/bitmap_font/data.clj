(ns gdl.bitmap-font.data)

(defprotocol Data
  (scale-x [font-data])
  (set-scale! [font-data scale])
  (set-markup-enabled! [font-data bool]))
