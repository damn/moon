(ns quest.cyberdungeon.gdx.actor
  (:import (com.badlogic.gdx.scenes.scene2d Actor))
  (:refer-clojure :exclude [name])
  (:require [quest.cyberdungeon.gdx.align :as align]
            [quest.cyberdungeon.gdx.event-listener :as event-listener]
            [quest.cyberdungeon.gdx.touchable :as touchable]
            [quest.cyberdungeon.gdx.vector2 :as vector2]))

(defn create
  [{:keys [act! draw!]}]
  (proxy [Actor] []
    (act [delta]
      (act! this delta)
      (let [^Actor this this]
        (proxy-super act delta)))
    (draw [batch parent-alpha]
      (draw! this batch parent-alpha))))

(defn as ^Actor [x]
  x)

(defprotocol PActor
  (get-width [actor])
  (get-height [actor])
  (get-x [actor])
  (get-y [actor])
  (get-stage [actor])
  (add-listener! [actor listener])
  (remove! [actor])
  (set-touchable! [actor touchable])
  (user-object [actor])
  (set-user-object! [actor obj])
  (set-name! [actor name])
  (parent [actor])
  (stage->local-coordinates [actor v2])
  (hit [actor x y touchable?])
  (visible? [actor])
  (set-visible! [actor v])
  (set-position! [actor x y] [actor x y align])
  (first-ascendant [actor class]))

(extend-type Actor
  PActor
  (get-width [actor]
    (.getWidth actor))
  (get-height [actor]
    (.getHeight actor))
  (get-x [actor]
    (.getX actor))
  (get-y [actor]
    (.getY actor))
  (get-stage [actor]
    (.getStage actor))
  (add-listener!
    [actor listener]
    (.addListener actor (event-listener/as listener)))
  (remove! [actor]
    (.remove actor))
  (set-touchable!
    [actor touchable]
    (.setTouchable actor (touchable/as touchable)))
  (user-object [actor]
    (.getUserObject actor))
  (set-user-object!  [actor obj]
    (.setUserObject actor obj))
  (set-name! [actor name]
    (.setName actor name))
  (parent [actor]
    (.getParent actor))
  (stage->local-coordinates [actor v2]
    (.stageToLocalCoordinates actor (vector2/as v2)))
  (hit [actor x y touchable?]
    (.hit actor (float x) (float y) touchable?))
  (visible? [actor]
    (.isVisible actor))
  (set-visible!  [actor v]
    (.setVisible actor v))
  (set-position!
    ([actor x y]
     (.setPosition actor (float x) (float y)))
    ([actor x y align]
     (.setPosition actor (float x) (float y) (align/as align))))
  (first-ascendant [actor class]
    (.firstAscendant actor class)))

(defn name [actor]
  (.getName actor))
