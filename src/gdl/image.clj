(ns gdl.image
  (:import (com.badlogic.gdx.scenes.scene2d.ui Image))
  (:require [gdl.drawable :as drawable]
            [gdl.texture :as texture]
            [gdl.texture-region :as texture-region]))

(defn create-from-texture
  [texture]
  (Image. (texture/coerce texture)))

(defn create-from-drawable
  [drawable]
  (Image. (drawable/coerce drawable)))

(defn create-from-texture-region
  [texture-region]
  (Image. (texture-region/coerce texture-region)))

(defn set-drawable!
  [^Image image drawable]
  (.setDrawable image (drawable/coerce drawable)))
