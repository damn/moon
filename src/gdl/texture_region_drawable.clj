(ns gdl.texture-region-drawable
  (:import (com.badlogic.gdx.scenes.scene2d.utils TextureRegionDrawable))
  (:require [gdl.color :as color]
            [com.github.damn.gdl :as gdl]))

(defn create [texture-region]
  (TextureRegionDrawable. (gdl/as-region texture-region)))

(defn set-min-size! [^TextureRegionDrawable drawable width height]
  (.setMinSize drawable width height))

(defn tint
  [^TextureRegionDrawable drawable color]
  (.tint drawable (color/coerce color)))
