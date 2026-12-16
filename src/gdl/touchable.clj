(ns gdl.touchable
  (:import (com.badlogic.gdx.scenes.scene2d Touchable)))

(def disabled Touchable/disabled)

(defn coerce ^Touchable [x]
  x)
