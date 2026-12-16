(ns gdl.pixmap
  (:import (com.badlogic.gdx.graphics Pixmap Pixmap$Format))
  (:require [gdl.file-handle :as file-handle]))

(defn create
  ([file-handle]
   (Pixmap. (file-handle/coerce file-handle)))
  ([width height ^Pixmap$Format pixmap-format]
   (Pixmap. (int width) (int height) pixmap-format)))

(defn set-color!
  [^Pixmap pixmap r g b a]
  (.setColor pixmap (float r) (float g) (float b) (float a)))

(defn draw-pixel!
  [^Pixmap pixmap x y]
  (.drawPixel pixmap (int x) (int y)))
