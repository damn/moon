(ns com.github.damn.gdx.bitmap-font
  (:import (com.badlogic.gdx.graphics.g2d BitmapFont BitmapFont$BitmapFontData))
  (:require [com.github.damn.gdx.batch :as batch]
            [com.github.damn.gdx.align :refer [k->align]]))

(defprotocol PBitmapFont
  (data [_])
  (draw! [_ batch text x y target-width align wrap?])
  (line-height [_])
  (set-use-integer-positions! [_ bool]))

(defprotocol Data
  (scale-x [font-data])
  (set-scale! [font-data scale])
  (set-markup-enabled! [font-data bool]))

(extend-type BitmapFont
  PBitmapFont
  (data [font]
    (.getData font))
  (draw! [font batch text x y target-width align wrap?]
    (.draw font 
           (batch/coerce batch)
           text 
           (float x) 
           (float y) 
           (float target-width) 
           (k->align align) 
           wrap?))
  (line-height [font]
    (.getLineHeight font))
  (set-use-integer-positions! [font v]
    (.setUseIntegerPositions font v)))

(extend-type BitmapFont$BitmapFontData
  Data
  (scale-x [font-data]
    (.scaleX font-data))
  (set-scale! [font-data scale]
    (.setScale font-data scale))
  (set-markup-enabled! [font-data v]
    (set! (.markupEnabled font-data) v)))
