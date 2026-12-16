(ns gdl.table)

(defprotocol Table
  (add! [table actor])
  (row! [table])
  (defaults [table])
  (set-fill-parent! [table flag?]))

