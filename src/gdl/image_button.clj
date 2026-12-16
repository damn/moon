(ns gdl.image-button
  (:import (com.badlogic.gdx.scenes.scene2d.ui ImageButton))
  (:require [gdl.drawable :as drawable]))

(defn create [drawable]
  (ImageButton. (drawable/coerce drawable)))
