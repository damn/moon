(ns com.github.damn.gdx.color
  (:import (com.badlogic.gdx.graphics Color)))

(defn ->Color
  ^Color 
  [[r g b a]]
  (Color. r g b a))

(defn float-bits 
  ^Float 
  [[r g b a]]
  (Color/toFloatBits (float r) (float g) (float b) (float a)))

