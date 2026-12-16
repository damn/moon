(ns gdl.free-type-font-generator.parameter
  (:import (com.badlogic.gdx.graphics.g2d.freetype FreeTypeFontGenerator$FreeTypeFontParameter))
  (:require [gdl.texture-filter :as texture-filter]))

(defn create []
  (FreeTypeFontGenerator$FreeTypeFontParameter.))

(defn set-size!
  [^FreeTypeFontGenerator$FreeTypeFontParameter parameter size]
  (set! (.size parameter) size))

(defn set-min-filter!
  [^FreeTypeFontGenerator$FreeTypeFontParameter parameter filter]
  (set! (.minFilter parameter) (texture-filter/coerce filter)))

(defn set-mag-filter!
  [^FreeTypeFontGenerator$FreeTypeFontParameter parameter filter]
  (set! (.magFilter parameter) (texture-filter/coerce filter)))

(defn coerce ^FreeTypeFontGenerator$FreeTypeFontParameter [x]
  x)
