(ns gdl.bitmap-font)

(defprotocol BitmapFont
  (data [_])
  (draw [_ batch text x y target-width align wrap?])
  (line-height [_])
  (set-use-integer-positions! [_ bool]))
