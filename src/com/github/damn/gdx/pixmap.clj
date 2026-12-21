(ns com.github.damn.gdx.pixmap
  (:import (com.badlogic.gdx.graphics Pixmap
                                      Pixmap$Format))
  (:require [com.github.damn.gdx.file-handle :refer [as-file-handle]]))

(defn as-pixmap ^Pixmap [x]
  x)

(defn pm-set-color!
  [^Pixmap pixmap r g b a]
  (.setColor pixmap (float r) (float g) (float b) (float a)))

(defn draw-pixel!
  [^Pixmap pixmap x y]
  (.drawPixel pixmap (int x) (int y)))

(defn k->pixel-format
  ^Pixmap$Format
  [k]
  (case k
    :pixmap.format/rgba8888 Pixmap$Format/RGBA8888))

(defn pixmap
  ([file-handle]
   (Pixmap. (as-file-handle file-handle)))
  ([width height pixmap-format]
   (Pixmap. (int width) (int height) (k->pixel-format pixmap-format))))
