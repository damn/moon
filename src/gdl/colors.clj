(ns gdl.colors
  (:import (com.badlogic.gdx.graphics Colors))
  (:require [gdl.color :as color]))

(defn put
  [^String name color]
  (Colors/put name (color/coerce color)))
