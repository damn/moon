(ns gdl.texture-filter
  (:import (com.badlogic.gdx.graphics Texture$TextureFilter)))

(def linear Texture$TextureFilter/Linear)

(defn coerce ^Texture$TextureFilter [x]
  x)
