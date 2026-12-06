(ns aoc.day06
  (:require
   [clojure.test :refer [deftest is]]
   [clojure.string :as str]))

(defn parse [input]
  (->> input
       str/split-lines
       (map #(map parse-long (re-seq #"\d+" %)))))

(defn to-graph [input]
  (reduce
   (fn [graph [light & neighbors]]
     (reduce (fn [graph neighbor]
               (-> graph
                   (update light (fnil conj #{}) neighbor)
                   (update neighbor (fnil conj #{}) light)))
             graph neighbors))
   {}
   (parse input)))

(defn boundaries [graph]
  (->> graph
       (keep (fn [[k v]] (when (< (count v) 4) k)))
       set))

(defn distances [graph starts]
  (loop [queue starts
         depth 0
         dist-map (zipmap starts (repeat 0))]
    (let [next-queue (set (remove #(contains? dist-map %) (mapcat graph queue)))]
      (if (empty? next-queue)
        dist-map
        (recur next-queue
               (inc depth)
               (into dist-map (for [n next-queue] [n (inc depth)])))))))

(defn r-c [n a b]
  [(quot (- (+ a b) (dec n)) 2)
   (quot (+ (- a b) (dec n)) 2)])

(defn orientations [[r c]]
  [[r c] [r (- c)] [(- r) c] [(- r) (- c)]
   [c r] [c (- r)] [(- c) r] [(- c) (- r)]])

(defn part1 [input]
  (let [graph (to-graph input)
        dist-map (distances graph (boundaries graph))]
    (key (apply max-key val dist-map))))

(defn part2
  ([input]
   (part2 input [[47 30] [29 59] [56 35]] 2026))
  ([input [t1 t2 t3] light]
   (let [graph (to-graph input)
         c (keep (fn [[k v]] (when (= (count v) 2) k)) graph)
         n (long (Math/sqrt (count graph)))
         a (first c)
         dist-a (distances graph #{a})
         b (some #(when (= (dist-a %) (dec n)) %) c)
         dist-b (distances graph #{b})
         start-positions (into {} (for [l (keys graph)]
                                    [l (r-c n (dist-a l) (dist-b l))]))
         grids (for [i (range 8)] (update-vals start-positions #((orientations %) i)))
         offset-grids (map (fn [grid]
                             (let [slide-distance (mapv - t1 (grid 1))]
                               (update-vals grid #(mapv + % slide-distance))))
                           grids)
         correct-grid (first (filter #(and
                                       (= (% 2) t2) (= (% 3) t3))
                                     offset-grids))]
     (correct-grid light))))

(def sample "7-8
6-9,8
1-4,6
5-7,6,2
9-2,4
3-1
8-3
")

(deftest part1-test
  (is (= 6 (part1 sample))))

(deftest part2-test
  (is (= [12, 22] (part2 sample [[11 20] [10 22] [12 20]] 7))))
