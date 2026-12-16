(ns gdl.pixmap
  (:import (com.badlogic.gdx.graphics Pixmap))
  (:require [gdl.file-handle :as file-handle]
            [gdl.pixmap-format :as pixmap-format]))

(defn coerce ^Pixmap [x]
  x)

(defn create
  ([file-handle]
   (Pixmap. (file-handle/coerce file-handle)))
  ([width height pixmap-format]
   (Pixmap. (int width) (int height) (pixmap-format/coerce pixmap-format))))

(defn set-color!
  [^Pixmap pixmap r g b a]
  (.setColor pixmap (float r) (float g) (float b) (float a)))

(defn draw-pixel!
  [^Pixmap pixmap x y]
  (.drawPixel pixmap (int x) (int y)))
