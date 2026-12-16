(ns gdl.free-type-font-generator
  (:import (com.badlogic.gdx.graphics.g2d.freetype FreeTypeFontGenerator))
  (:require [gdl.file-handle :as file-handle]
            [gdl.free-type-font-generator.parameter :as parameter]))

(defn create [file-handle]
  (FreeTypeFontGenerator. (file-handle/coerce file-handle)))

(defn generate-font
  [generator parameter]
  (FreeTypeFontGenerator/.generateFont generator (parameter/coerce parameter)))
