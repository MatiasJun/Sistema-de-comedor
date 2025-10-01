import { useChangeTitle } from "@/hooks/use-change-title";
import { Suspense } from "react";

interface Props {
  Component: React.ComponentType;
  title: string;
}

export const PageWrapper: React.FC<Props> = ({
  Component,
  title,
}) => {
  useChangeTitle(title);
  return (
    <Suspense
      fallback={
        <div>
          <p>loading</p>
        </div>
      }
    >
      <Component />
    </Suspense>
  );
};
