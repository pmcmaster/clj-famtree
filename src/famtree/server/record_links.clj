(ns famtree.server.record-links)

;; Store of the links between records
;; Map keyed on record hash, value is a list of linked record hashes
(def rec-links (atom {}))

(defn linked-rec-hashes-for
  "Retrieve records linked to the one represented by `rec-hash-str`"
  [rec-hash]
  (println rec-hash)
  (let [rec-hash-str (str rec-hash)]
    (get @rec-links rec-hash-str)))

(defn link-records
  "Link two records by adding their hashes to the store.
  Links are bi-directional"
  [rec1-hash rec2-hash]
  (swap! rec-links assoc rec1-hash
         (conj (get @rec-links rec1-hash #{}) rec2-hash))
  (swap! rec-links assoc rec2-hash
         (conj (get @rec-links rec2-hash #{}) rec1-hash)))

