(ns gdl.pixmap-format
  (:import (com.badlogic.gdx.graphics Pixmap$Format)))

(def RGBA8888 Pixmap$Format/RGBA8888)

(defn coerce ^Pixmap$Format [x]
  x)
