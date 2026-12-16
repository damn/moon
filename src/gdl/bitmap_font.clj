(ns gdl.bitmap-font
  (:import (com.badlogic.gdx.graphics.g2d BitmapFont))
  (:require [gdl.align :as align]
            [gdl.batch :as batch]))

(defn data
  [^BitmapFont font]
  (.getData font))

(defn draw
  [^BitmapFont font batch text x y target-width align wrap?]
  (.draw font 
         (batch/coerce batch)
         text 
         (float x) 
         (float y) 
         (float target-width) 
         (align/coerce align) 
         wrap?))

(defn line-height
  [^BitmapFont font]
  (.getLineHeight font))

(defn set-use-integer-positions!
  [^BitmapFont font v]
  (.setUseIntegerPositions font v))
