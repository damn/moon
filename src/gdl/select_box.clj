(ns gdl.select-box
  (:import (com.badlogic.gdx.scenes.scene2d.ui SelectBox))
  (:require [com.github.damn.gdl :as gdl]))

(defn create [skin]
  (SelectBox. (gdl/as-skin skin)))

(defn set-items!
  "Set the backing Array that makes up the choices available in the SelectBox"
  [^SelectBox select-box items]
  (.setItems select-box ^"[Ljava.lang.Object;" items))

(defn set-selected!
  "Sets the selection to only the passed item, if it is a possible choice, else selects the first item."
  [^SelectBox select-box item]
  (.setSelected select-box item))

(defn selected [^SelectBox select-box]
  (.getSelected select-box))
