(ns gdl.disposable
  (:import (com.badlogic.gdx.utils Disposable)))

(defn dispose!
  [^Disposable disposable]
  (.dispose disposable))
