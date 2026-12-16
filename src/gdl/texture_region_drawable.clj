(ns gdl.texture-region-drawable
  (:import (com.badlogic.gdx.scenes.scene2d.utils TextureRegionDrawable))
  (:require [com.github.damn.gdl :as gdl :refer [as-color]]))

(defn create [texture-region]
  (TextureRegionDrawable. (gdl/as-region texture-region)))

(defn set-min-size! [^TextureRegionDrawable drawable width height]
  (.setMinSize drawable width height))

(defn tint
  [^TextureRegionDrawable drawable color]
  (.tint drawable (as-color color)))
