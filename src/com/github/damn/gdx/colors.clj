(ns com.github.damn.gdx.colors
  (:import (com.badlogic.gdx.graphics Colors))
  (:require [com.github.damn.gdx.color :refer [->Color]]))

(defn put!
  [name color]
  (Colors/put name (->Color color)))
