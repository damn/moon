(ns gdl.table)

(defprotocol Table
  (row! [table])
  (defaults [table])
  (set-fill-parent! [table flag?]))

