import KMeansFormAndResult from "@/app/k-means/KMeansFormAndResult"
import Hero from "@/components/Hero"
import type {Metadata} from "next"

export const metadata: Metadata = {
    title: "K-Means | VICX"
}

export default function KMeansPage() {
    return (
        <main className="content">
            <Hero
                title="K-Means Clustering"
                lead="Cluster grades into meaningful groups with the K-Means algorithm"
            />

            <KMeansFormAndResult/>
        </main>
    )
}
