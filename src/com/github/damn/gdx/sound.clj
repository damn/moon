(ns com.github.damn.gdx.sound
  (:import (com.badlogic.gdx.audio Sound)))

(defn play!
  [^Sound sound]
  (.play sound))
