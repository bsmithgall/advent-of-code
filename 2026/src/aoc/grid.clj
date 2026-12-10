(ns aoc.grid
  (:require
   [clojure.string :as str]))

(defn parse-grid [input]
  (let [lines (str/split-lines (str/trimr input))
        cells (into {} (for [[r row] (map-indexed vector lines)
                             [c value] (map-indexed vector row)]
                         [[r c] value]))]
    {:cells cells
     :h (count lines)
     :w (count (first lines))}))

(defn coords-of [grid value]
  (set (for [[k v] (:cells grid) :when (= v value)] k)))

(def offsets {:up [-1 0], :down [1 0], :left [0 -1], :right [0 1]})

(defn move [[r c] dir]
  (let [[dr dc] (offsets dir)]
    [(+ r dr) (+ c dc)]))

(defn neighbors [coord] (map #(move coord %) (keys offsets)))