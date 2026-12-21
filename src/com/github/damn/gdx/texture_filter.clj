(ns com.github.damn.gdx.texture-filter
  (:import (com.badlogic.gdx.graphics Texture$TextureFilter)))

(defn k->texture-filter 
  ^Texture$TextureFilter 
  [k]
  (case k
    :texture.filter/linear Texture$TextureFilter/Linear))

