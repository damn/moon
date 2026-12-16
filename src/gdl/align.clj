(ns gdl.align
  (:import (com.badlogic.gdx.utils Align)))

(defprotocol Coerce
  (coerce [_]))

(extend-type clojure.lang.Keyword
  Coerce
  (coerce [k]
    (case k
      :align/center Align/center)))
