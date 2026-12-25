(ns quest.cyberdungeon.gdx.button-group
  (:import (com.badlogic.gdx.scenes.scene2d.ui ButtonGroup))
  (:require [quest.cyberdungeon.gdx.button :as button]))

(defn create []
  (doto (ButtonGroup.)
    (.setMaxCheckCount 1)
    (.setMinCheckCount 0)))

(defprotocol PButtonGroup
  (add! [button-group button])
  (remove! [button-group button])
  (checked [button-group]))

(extend-type ButtonGroup
  PButtonGroup
  (add! [button-group button]
    (.add button-group (button/as button)))
  (remove! [button-group button]
    (.remove button-group (button/as button)))
  (checked [button-group]
    (.getChecked button-group)))
