(ns gdl.texture-region-drawable
  (:import (com.badlogic.gdx.scenes.scene2d.utils TextureRegionDrawable))
  (:require [gdl.color :as color]
            [gdl.texture-region :as texture-region]))

(defn create [texture-region]
  (TextureRegionDrawable. (texture-region/coerce texture-region)))

(defn set-min-size! [^TextureRegionDrawable drawable width height]
  (.setMinSize drawable width height))

(defn tint
  [^TextureRegionDrawable drawable color]
  (.tint drawable (color/coerce color)))
