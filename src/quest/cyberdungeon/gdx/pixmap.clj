(ns quest.cyberdungeon.gdx.pixmap
  (:import (com.badlogic.gdx.graphics Pixmap Pixmap$Format))
  (:require [quest.cyberdungeon.gdx.file-handle :as file-handle]))

(defn- k->pixel-format
  ^Pixmap$Format
  [k]
  (case k
    :pixmap.format/rgba8888 Pixmap$Format/RGBA8888))

(defn as
  ^Pixmap [x]
  x)

(defn set-color!
  [^Pixmap pixmap r g b a]
  (.setColor pixmap (float r) (float g) (float b) (float a)))

(defn draw-pixel!
  [^Pixmap pixmap x y]
  (.drawPixel pixmap (int x) (int y)))

(defn create
  ([file-handle]
   (Pixmap. (file-handle/as file-handle)))
  ([width height pixmap-format]
   (Pixmap. (int width) (int height) (k->pixel-format pixmap-format))))
