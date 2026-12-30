import Hero from "@/components/Hero"
import CalculatorFormAndResult from "@/app/tomcat/CalculatorFormAndResult"
import type {Metadata} from "next"

export const metadata: Metadata = {
    title: "Tomcat | VICX"
}

export default function TomcatPage() {
    return (
        <main className="content">
            <Hero
                title="Simple Calculator"
                lead="Simple Spring Boot calculator hosted by Tomcat"
            />
            <CalculatorFormAndResult/>
        </main>
    )
}
