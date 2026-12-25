(ns quest.cyberdungeon.gdx.touchable
  (:import (com.badlogic.gdx.scenes.scene2d Touchable)))

(defn as
  ^Touchable 
  [k]
  (case k 
    :touchable/disabled Touchable/disabled))

