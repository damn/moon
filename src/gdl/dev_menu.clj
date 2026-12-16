(ns gdl.dev-menu
  (:require [com.github.damn.gdl :as gdl]
            [gdl.actor :as actor]
            [gdl.change-listener :as change-listener]
            [gdl.cell :as cell]
            [gdl.event :as event]
            [gdl.group :as group]
            [gdl.label :as label]
            [gdl.layout :as layout]
            [gdl.image :as image]
            [gdl.stage :as stage]
            [gdl.table :as table]
            [gdl.text-button :as text-button]
            [gdl.touchable :as touchable]
            [gdl.window :as window]))

(defn- set-label-text-actor [label-widget text-fn]
  (actor/create
    {:act!
     (fn [this _delta]
       (when (actor/stage this)
         (label/set-text! label-widget (text-fn))))
     :draw!
     (fn [_this _batch _parent-alpha])}))

(defn- add-upd-label!
  ([skin tbl text-fn icon]
   (let [lbl (label/create "" skin)
         sub-table (gdl/table)]
     (doseq [c [{:actor (image/create-from-texture icon)}
                {:actor lbl}]]
       (table/add! sub-table (:actor c)))
     (table/row! sub-table)
     (layout/pack! sub-table)
     (group/add-actor! tbl (set-label-text-actor lbl text-fn))
     (doto (table/add! tbl sub-table)
       (cell/right!)
       (cell/expand-x!))))
  ([skin tbl text-fn]
   (let [lbl (label/create "" skin)]
     (group/add-actor! tbl (set-label-text-actor lbl text-fn))
     (doto (table/add! tbl lbl)
       (cell/right!)
       (cell/expand-x!)))))

(defn- main-table [skin menus update-labels]
  (let [table (gdl/table)]
    (doseq [cell (for [{:keys [label items]} menus]
                   {:actor
                    (doto (text-button/create label skin)
                      (actor/add-listener! (change-listener/create
                                       (fn [event actor]
                                         (let [stage (event/stage event)]
                                           (stage/add-actor! stage
                                                      (let [window (window/create label skin)]
                                                        (doseq [{:keys [label on-click]} items]
                                                          (table/add! window (doto (text-button/create label skin)
                                                                         (actor/add-listener! (change-listener/create
                                                                                          (fn [_event _actor]
                                                                                            (on-click)))))))
                                                        (table/row! window)
                                                        (layout/pack! window)
                                                        (table/add! (window/title-table window)
                                                              (doto (text-button/create "X" skin)
                                                                (actor/add-listener! (change-listener/create
                                                                                 (fn [_event _actor]
                                                                                   (actor/remove! window))))))
                                                        window)))))))})]
      (table/add! table (:actor cell)))
    (table/row! table)
    (layout/pack! table)
    (doseq [{:keys [label update-fn icon]} update-labels]
      (let [update-fn #(str label ": " (update-fn))]
        (if icon
          (add-upd-label! skin table update-fn icon)
          (add-upd-label! skin table update-fn))))
    table))

(defn create
  [{:keys [menus update-labels skin]}]
  (let [table (gdl/table)]
    (doto (table/add! table (main-table skin menus update-labels))
      (cell/expand-x!)
      (cell/fill-x!)
      (cell/colspan! 1))
    (table/row! table)
    (doto (table/add! table (doto (label/create "" skin)
                        (actor/set-touchable! touchable/disabled)))
      (cell/expand!)
      (cell/fill-x!)
      (cell/fill-y!))
    (table/row! table)
    (doto table
      (layout/pack!)
      (table/set-fill-parent! true))))
