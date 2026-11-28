import { createFileRoute } from "@tanstack/react-router";
import { PortoApp } from "@/components/porto/PortoApp";

export const Route = createFileRoute("/")({
  component: Home,
});

function Home() {
  return <PortoApp />;
}
