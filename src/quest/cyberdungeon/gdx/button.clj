(ns quest.cyberdungeon.gdx.button
  (:import (com.badlogic.gdx.scenes.scene2d.ui Button)))

(defn as
  ^Button [x]
  x)

(defn button? [x]
  (instance? Button x))
