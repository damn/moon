(ns quest.cyberdungeon.gdx.colors
  (:import (com.badlogic.gdx.graphics Colors))
  (:require [quest.cyberdungeon.gdx.color :as color]))

(defn put!
  [name color]
  (Colors/put name (color/as color)))
