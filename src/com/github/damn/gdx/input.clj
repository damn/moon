(ns com.github.damn.gdx.input
  (:import (com.badlogic.gdx Input)))

(defn set-input-processor!
  [^Input input processor]
  (.setInputProcessor input processor))

(defn x [input]
  (Input/.getX input))

(defn y [input]
  (Input/.getY input))

(defn key-just-pressed?
  [^Input input key]
  (.isKeyJustPressed input key))

(defn key-pressed?
  [^Input input key]
  (.isKeyPressed input key))

(defn button-just-pressed?
  [^Input input button]
  (.isButtonJustPressed input (int button)))

