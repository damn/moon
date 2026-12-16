(ns gdl.button-group
  (:import (com.badlogic.gdx.scenes.scene2d.ui ButtonGroup))
  (:require [gdl.button :as button]))

(defn create []
  (ButtonGroup.))

(defn add!
  "Adds a new cell with a label. This may only be called if a skin has been set with table or
  set skin."
  [^ButtonGroup button-group button]
  (.add button-group (button/coerce button)))

(defn remove!
  "Removes this actor from its parent, if it has a parent."
  [^ButtonGroup button-group button]
  (.remove button-group (button/coerce button)))

(defn checked [^ButtonGroup button-group]
  (.getChecked button-group))

(defn set-max-check-count!
  "Sets the maximum number of buttons that can be checked. Set to -1 for no maximum. Default is 1."
  [^ButtonGroup button-group n]
  (.setMaxCheckCount button-group (int n)))

(defn set-min-check-count!
  "Sets the minimum number of buttons that must be checked. Default is 1."
  [^ButtonGroup button-group n]
  (.setMinCheckCount button-group (int n)))
