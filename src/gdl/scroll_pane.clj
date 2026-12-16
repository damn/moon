(ns gdl.scroll-pane
  (:import (com.badlogic.gdx.scenes.scene2d.ui ScrollPane))
  (:require [gdl.actor :as actor]
            [gdl.skin :as skin]))

(defn create
  [actor skin]
  (ScrollPane. (actor/coerce actor) (skin/coerce skin)))
